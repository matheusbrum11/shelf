package com.mns.shelf.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.mns.shelf.data.local.ShelfDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ShelfDatabaseMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val name = "migration-test.db"

    @Before
    fun createVersionOne() {
        context.deleteDatabase(name)
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { db ->
            db.execSQL(
                "CREATE TABLE `products` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, " +
                    "`category` TEXT NOT NULL, `priceCents` INTEGER NOT NULL, `rating` REAL NOT NULL, " +
                    "`stock` INTEGER NOT NULL, `emoji` TEXT NOT NULL, `tint` TEXT NOT NULL, " +
                    "`syncedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))",
            )
            db.execSQL("CREATE TABLE `favorites` (`productId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`productId`))")
            db.execSQL("INSERT INTO products VALUES ('p-1', 'Cheddar', 'd', 'Dairy', 2490, 4.8, 6, '🧀', '#F5C451', 1)")
            db.execSQL("INSERT INTO favorites VALUES ('p-1', 1)")
            db.version = 1
        }
    }

    @After
    fun tearDown() {
        context.deleteDatabase(name)
    }

    @Test
    fun `migration from 1 to 2 keeps products and favorites`() = runTest {
        val database = Room.databaseBuilder(context, ShelfDatabase::class.java, name)
            .addMigrations(ShelfDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        val favorites = database.productDao().observeFavorites().first()

        assertThat(favorites.map { it.product.id }).containsExactly("p-1")
        assertThat(favorites.single().product.isLocal).isFalse()
        assertThat(favorites.single().product.stock).isEqualTo(6)
        database.close()
    }
}
