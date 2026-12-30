package com.jeluchu.jchucomponents.network.handler

import android.Manifest
import android.content.Context
import android.net.NetworkCapabilities
import androidx.annotation.RequiresPermission
import com.jeluchu.jchucomponents.network.extensions.connectivityManager

actual class NetworkHandler(
    private val context: Context
) {
    @RequiresPermission(value = Manifest.permission.ACCESS_NETWORK_STATE)
    actual fun isNetworkAvailable(): Boolean {
        val capabilities = activeCapabilities() ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)
    }

    @RequiresPermission(value = Manifest.permission.ACCESS_NETWORK_STATE)
    actual fun isWifiConnected(): Boolean {
        val capabilities = activeCapabilities() ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    @RequiresPermission(value = Manifest.permission.ACCESS_NETWORK_STATE)
    private fun activeCapabilities(): NetworkCapabilities? =
        context.connectivityManager.run { getNetworkCapabilities(activeNetwork) }
}
