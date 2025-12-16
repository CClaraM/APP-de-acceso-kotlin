package com.dcl.accessapp.ui.enrollment.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedButton

@Composable
fun FingerprintSection(
    fingerprintCaptured: Boolean,
    selectedFinger: String?,
    onFingerSelected: (String) -> Unit,
    onTemplateReady: (String) -> Unit,
    onFingerCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF303030))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (selectedFinger == null) {
            OutlinedButton(onClick = {
                // abrir dialogo seleccion dedo
            }) {
                Text("Seleccionar dedo")
            }
        } else {
            Text("Dedo seleccionado: $selectedFinger", color = Color.White)
        }

        Spacer(Modifier.height(12.dp))

        if (!fingerprintCaptured) {
            Text("🖐️ Capturando huella...", color = Color.White)
        } else {
            Text("✔ Huella capturada", color = Color.Green)
        }
    }
}

