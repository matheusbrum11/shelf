package com.mns.shelf.core.observability

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ObservabilityModule {

    @Binds
    @Singleton
    abstract fun bindLogger(impl: LogcatLogger): Logger

    companion object {
        @Provides
        fun provideInitializer(logger: Logger): ObservabilityInitializer = ObservabilityInitializer {
            logger.info("App", "Debug observability ready: logs go to Logcat with the Shelf/ prefix")
        }
    }
}
