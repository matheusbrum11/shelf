package com.mns.shelf.core.observability

import io.sentry.Breadcrumb
import io.sentry.Sentry
import io.sentry.SentryLevel
import javax.inject.Inject

class SentryLogger @Inject constructor() : Logger {

    override fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        Sentry.addBreadcrumb(
            Breadcrumb().apply {
                category = tag
                this.message = message
                this.level = level.toSentryLevel()
            },
        )
        when {
            throwable != null && level >= LogLevel.WARN -> Sentry.captureException(throwable)
            level == LogLevel.ERROR -> Sentry.captureMessage("$tag: $message", SentryLevel.ERROR)
        }
    }

    override fun event(name: String, attributes: Map<String, Any?>) {
        Sentry.addBreadcrumb(
            Breadcrumb().apply {
                category = "event"
                message = name
                attributes.forEach { (key, value) -> setData(key, value.toString()) }
            },
        )
    }

    private fun LogLevel.toSentryLevel(): SentryLevel = when (this) {
        LogLevel.DEBUG -> SentryLevel.DEBUG
        LogLevel.INFO -> SentryLevel.INFO
        LogLevel.WARN -> SentryLevel.WARNING
        LogLevel.ERROR -> SentryLevel.ERROR
    }
}
