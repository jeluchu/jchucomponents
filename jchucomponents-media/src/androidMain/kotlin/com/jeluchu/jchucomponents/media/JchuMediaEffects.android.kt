package com.jeluchu.jchucomponents.media

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

@Composable
actual fun rememberJchuPictureInPicture(): JchuPictureInPicture {
    val context = LocalContext.current
    return remember(context) {
        val activity = context.findActivity()
        val supported =
            activity != null &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        JchuPictureInPicture(supported) {
            // The activity must declare android:supportsPictureInPicture="true"; otherwise the system refuses.
            runCatching { activity?.enterPictureInPictureMode(PictureInPictureParams.Builder().build()) }
        }
    }
}

@Composable
actual fun JchuLandscapeImmersiveEffect() {
    val activity = LocalContext.current.findActivity()
    // Saved across the activity recreation that rotating causes, so the orientation from before this effect is not lost.
    val originalOrientation =
        rememberSaveable { activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    DisposableEffect(activity) {
        val window = activity?.window
        val controller = window?.let { WindowInsetsControllerCompat(it, it.decorView) }

        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window?.let {
            WindowCompat.setDecorFitsSystemWindows(it, false)
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        }

        onDispose {
            // When the activity is only being recreated (the rotation we asked for), restoring would rotate back and recreate
            // it again, forever.
            if (activity?.isChangingConfigurations == true) return@onDispose
            activity?.requestedOrientation = originalOrientation
            window?.let {
                controller?.show(WindowInsetsCompat.Type.systemBars())
                WindowCompat.setDecorFitsSystemWindows(it, true)
            }
        }
    }
}
