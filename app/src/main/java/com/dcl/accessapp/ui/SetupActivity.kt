package com.dcl.accessapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.dcl.accessapp.ui.setup.SetupScreen
import androidx.compose.material3.MaterialTheme

class SetupActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                SetupScreen(
                    onComplete = {
                        finish() // BootSequenceActivity se encarga del flujo
                    }
                )
            }
        }
    }
}
