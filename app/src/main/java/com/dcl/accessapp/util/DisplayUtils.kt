package com.dcl.accessapp.util

import android.content.Context
import android.provider.Settings
import android.util.Log

object DisplayUtils {

    fun maximizeBrightness(context: Context) {
        try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                255
            )
        } catch (e: Exception) {
            Log.e("DisplayUtils", "Error setting brightness", e)
        }
    }

    fun dimTo(context: Context, level: Int) {
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            level.coerceIn(5, 255)
        )
    }
}
