package com.mns.shelf.testing

import com.mns.shelf.core.observability.LogLevel
import com.mns.shelf.core.observability.Logger

class RecordingLogger : Logger {

    data class Entry(val level: LogLevel, val tag: String, val message: String, val throwable: Throwable?)

    val entries = mutableListOf<Entry>()
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        entries += Entry(level, tag, message, throwable)
    }

    override fun event(name: String, attributes: Map<String, Any?>) {
        events += name to attributes
    }
}
