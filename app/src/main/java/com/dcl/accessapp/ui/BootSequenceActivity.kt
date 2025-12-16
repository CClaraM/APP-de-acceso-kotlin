package com.dcl.accessapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.util.UnstableApi
import com.dcl.accessapp.ui.boot.BootSequenceScreen
import androidx.core.view.WindowInsetsCompat
import com.dcl.accessapp.domain.models.BootResult
import android.view.WindowManager

class BootSequenceActivity : ComponentActivity() {
    @UnstableApi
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

        // Oculta barras de estado y navegación
        controller.hide(
            WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()
        )

        // Opcional: comportamiento para que reaparezcan brevemente al deslizar
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            MaterialTheme {
                BootSequenceScreen { result ->
                    when (result) {
                        BootResult.GO_SETUP -> {
                            startActivity(Intent(this, SetupActivity::class.java))
                            finish()
                        }
                        BootResult.GO_MAIN -> {
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }
                    }
                }
            }
        }
    }
}
