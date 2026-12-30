package com.jeluchu.jchucomponents.network.handler

import platform.Network.nw_interface_type_wifi
import platform.Network.nw_interface_type_wired
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.Network.nw_path_uses_interface_type
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSEC_PER_MSEC
import platform.darwin.dispatch_queue_create
import platform.darwin.dispatch_semaphore_create
import platform.darwin.dispatch_semaphore_signal
import platform.darwin.dispatch_semaphore_wait
import platform.darwin.dispatch_time
import kotlin.concurrent.Volatile

/**
 * Connectivity of iOS and macOS, tracked with the Network framework. The first use waits for the system to report the
 * network (a few milliseconds, [FIRST_PATH_TIMEOUT_MILLIS] at most); if it does not, the device is assumed to be
 * online but not on Wi-Fi, so a large download never starts on mobile data by mistake.
 */
actual class NetworkHandler {
    actual fun isNetworkAvailable(): Boolean = pathMonitor.isOnline

    actual fun isWifiConnected(): Boolean = pathMonitor.isOnline && pathMonitor.isWifiOrWired
}

// Created on the first use and shared by every handler. Not an object: its callback runs on another thread, which would
// wait for the object to be initialized while the initializer waits for the callback.
private val pathMonitor = NetworkPathMonitor()

private class NetworkPathMonitor {
    @Volatile
    var isOnline: Boolean = true
        private set

    @Volatile
    var isWifiOrWired: Boolean = false
        private set

    init {
        val firstPath = dispatch_semaphore_create(0)
        val monitor = nw_path_monitor_create()
        nw_path_monitor_set_update_handler(monitor) { path ->
            isOnline = nw_path_get_status(path) == nw_path_status_satisfied
            isWifiOrWired =
                nw_path_uses_interface_type(path, nw_interface_type_wifi) ||
                nw_path_uses_interface_type(path, nw_interface_type_wired)
            dispatch_semaphore_signal(firstPath)
        }
        nw_path_monitor_set_queue(monitor, dispatch_queue_create("com.jeluchu.network.path", null))
        nw_path_monitor_start(monitor)
        dispatch_semaphore_wait(firstPath, dispatch_time(DISPATCH_TIME_NOW, FIRST_PATH_TIMEOUT_MILLIS * NSEC_PER_MSEC.toLong()))
    }
}

private const val FIRST_PATH_TIMEOUT_MILLIS = 250L
