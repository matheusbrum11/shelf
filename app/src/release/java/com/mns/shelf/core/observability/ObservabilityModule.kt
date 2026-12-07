package com.mns.shelf.core.observability

import com.mns.shelf.BuildConfig
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.sentry.android.core.SentryAndroid
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ObservabilityModule {

    @Binds
    @Singleton
    abstract fun bindLogger(impl: SentryLogger): Logger

    companion object {
        @Provides
        fun provideInitializer(): ObservabilityInitializer = ObservabilityInitializer { application ->
            SentryAndroid.init(application) { options ->
                options.dsn = BuildConfig.SENTRY_DSN
                options.release = "${BuildConfig.APPLICATION_ID}@${BuildConfig.VERSION_NAME}"
                options.environment = "release"
                options.tracesSampleRate = 0.2
            }
        }
    }
}
