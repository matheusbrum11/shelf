package com.mns.shelf.data.remote

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkSimulator @Inject constructor() {
    @Volatile
    var isOffline: Boolean = false
}
