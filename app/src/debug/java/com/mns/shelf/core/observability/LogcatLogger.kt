package com.mns.shelf.core.observability

import android.util.Log
import javax.inject.Inject

class LogcatLogger @Inject constructor() : Logger {

    override fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        val fullTag = "$PREFIX/$tag"
        when (level) {
            LogLevel.DEBUG -> Log.d(fullTag, message, throwable)
            LogLevel.INFO -> Log.i(fullTag, message, throwable)
            LogLevel.WARN -> Log.w(fullTag, message, throwable)
            LogLevel.ERROR -> Log.e(fullTag, message, throwable)
        }
    }

    override fun event(name: String, attributes: Map<String, Any?>) {
        Log.d("$PREFIX/Event", "$name $attributes")
    }

    private companion object {
        const val PREFIX = "Shelf"
    }
}
