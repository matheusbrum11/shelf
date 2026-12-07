package com.mns.shelf.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mns.shelf.core.observability.LogLevel
import com.mns.shelf.data.local.ShelfDatabase
import com.mns.shelf.data.remote.ProductApi
import com.mns.shelf.data.repository.OfflineFirstProductRepository
import com.mns.shelf.domain.model.AppError
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.model.RefreshResult
import com.mns.shelf.domain.model.StockAdjustmentResult
import com.mns.shelf.testing.RecordingLogger
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OfflineFirstProductRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var database: ShelfDatabase
    private lateinit var repository: OfflineFirstProductRepository
    private val dispatcher = StandardTestDispatcher()
    private val json = Json { ignoreUnknownKeys = true }
    private val logger = RecordingLogger()

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ShelfDatabase::class.java,
        ).allowMainThreadQueries().build()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ProductApi::class.java)
        repository = OfflineFirstProductRepository(api, database.productDao(), dispatcher, logger)
    }

    @After
    fun tearDown() {
        database.close()
        server.shutdown()
    }

    @Test
    fun `refresh stores products and keeps favorites across syncs`() = runTest(dispatcher) {
        server.enqueue(MockResponse().setBody(body("1", "2")))
        assertThat(repository.refresh()).isEqualTo(RefreshResult.Success)

        repository.toggleFavorite("1")

        server.enqueue(MockResponse().setBody(body("1", "3")))
        assertThat(repository.refresh()).isEqualTo(RefreshResult.Success)

        repository.observeProducts().test {
            val products = awaitItem()
            assertThat(products.map { it.id }).containsExactly("1", "3")
            assertThat(products.first { it.id == "1" }.isFavorite).isTrue()
        }
        repository.observeFavorites().test {
            assertThat(awaitItem().map { it.id }).containsExactly("1")
        }
    }

    @Test
    fun `maps http errors to server error and keeps cache`() = runTest(dispatcher) {
        server.enqueue(MockResponse().setBody(body("1")))
        repository.refresh()

        server.enqueue(MockResponse().setResponseCode(500))
        assertThat(repository.refresh()).isEqualTo(RefreshResult.Failure(AppError.SERVER))
        assertThat(logger.entries.last().level).isEqualTo(LogLevel.ERROR)
        assertThat(logger.events.map { it.first }).contains("catalog_synced")

        repository.observeProducts().test {
            assertThat(awaitItem().map { it.id }).containsExactly("1")
        }
    }

    @Test
    fun `maps connection failures to network error`() = runTest(dispatcher) {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        assertThat(repository.refresh()).isEqualTo(RefreshResult.Failure(AppError.NETWORK))
    }

    @Test
    fun `maps malformed payloads to server error`() = runTest(dispatcher) {
        server.enqueue(MockResponse().setBody("""{"unexpected":true}"""))
        assertThat(repository.refresh()).isEqualTo(RefreshResult.Failure(AppError.SERVER))
    }

    @Test
    fun `stock movements adjust stock and survive a sync`() = runTest(dispatcher) {
        server.enqueue(MockResponse().setBody(body("1")))
        repository.refresh()

        assertThat(repository.adjustStock("1", 10)).isEqualTo(StockAdjustmentResult.Success(13))
        assertThat(repository.adjustStock("1", -20)).isEqualTo(StockAdjustmentResult.InsufficientStock(13))
        assertThat(repository.adjustStock("missing", 1)).isEqualTo(StockAdjustmentResult.NotFound)

        server.enqueue(MockResponse().setBody(body("1")))
        repository.refresh()

        repository.observeProduct("1").test {
            assertThat(awaitItem()?.stock).isEqualTo(13)
        }
        repository.observeStockMovements("1").test {
            assertThat(awaitItem().map { it.delta }).containsExactly(10)
        }
    }

    @Test
    fun `locally created products are kept when the server list changes`() = runTest(dispatcher) {
        val id = repository.createProduct(
            ProductDraft(name = " Watermelon ", category = "Produce", priceCents = 990, stock = 4),
        )

        server.enqueue(MockResponse().setBody(body("1")))
        repository.refresh()

        repository.observeProducts().test {
            val products = awaitItem()
            assertThat(products.map { it.id }).containsExactly("1", id)
            val local = products.first { it.id == id }
            assertThat(local.name).isEqualTo("Watermelon")
            assertThat(local.isLocal).isTrue()
            assertThat(local.stock).isEqualTo(4)
        }
    }

    private fun body(vararg ids: String): String = ids.joinToString(
        prefix = """{"products":[""",
        postfix = "]}",
    ) { id ->
        """{"id":"$id","name":"Product $id","description":"d","category":"Produce","price_cents":100,"rating":4.0,"stock":3,"emoji":"🍎","tint":"#FF0000"}"""
    }
}
