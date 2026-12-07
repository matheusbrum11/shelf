package com.mns.shelf.core.observability

enum class LogLevel { DEBUG, INFO, WARN, ERROR }

interface Logger {
    fun log(level: LogLevel, tag: String, message: String, throwable: Throwable? = null)
    fun event(name: String, attributes: Map<String, Any?> = emptyMap())
}

fun Logger.debug(tag: String, message: String) = log(LogLevel.DEBUG, tag, message)

fun Logger.info(tag: String, message: String) = log(LogLevel.INFO, tag, message)

fun Logger.warn(tag: String, message: String, throwable: Throwable? = null) =
    log(LogLevel.WARN, tag, message, throwable)

fun Logger.error(tag: String, message: String, throwable: Throwable? = null) =
    log(LogLevel.ERROR, tag, message, throwable)
