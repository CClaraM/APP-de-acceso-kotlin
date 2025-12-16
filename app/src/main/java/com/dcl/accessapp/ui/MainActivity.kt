package com.dcl.accessapp.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.dcl.accessapp.ui.theme.AccessAppTheme
import com.dcl.accessapp.ui.navigation.AppRootScreen
import com.dcl.accessapp.data.db.AppDatabase
import com.dcl.accessapp.util.isLockTaskActive
import android.util.Log

class MainActivity : ComponentActivity() {
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        )

        // ✅ Permite que tu contenido ocupe todo el espacio de la pantalla
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // ✅ Control de barras con la versión correcta de compat
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        enableEdgeToEdge()

        // START LOCK TASK (modo kiosk)
        try {
            startLockTask()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Log.e("KIOSK", "LockTask active: ${isLockTaskActive(this)}")

        setContent {
            AccessAppTheme {
                AppRootScreen()
            }
        }
    }
}
