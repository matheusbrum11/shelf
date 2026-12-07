package com.mns.shelf.core.observability

import android.app.Application

fun interface ObservabilityInitializer {
    fun initialize(application: Application)
}
