package com.dcl.accessapp.ui.enrollment.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dcl.accessapp.data.entities.UserLocal
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun UserBiometricItem(
    user: UserLocal,
    allowFace: Boolean,
    allowFinger: Boolean,
    onEnrollFace: (UserLocal) -> Unit,
    onEnrollFinger: (UserLocal, String) -> Unit
) {

    var showFingerSelector by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${user.nombre} ${user.apellido}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = when (user.rol.lowercase()) {
                    "instructor" -> Color(0xFF1565C0)
                    "vigilancia" -> Color(0xFFFBC02D)
                    else -> Color(0xFF388E3C)
                }
            ) {
                Text(
                    text = user.rol.uppercase(),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        user.fichaNumero?.let {
            Text(
                text = "Ficha $it",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (allowFace) {
                Button(
                    onClick = { onEnrollFace(user) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Registrar Rostro")
                }
            }

            if (allowFinger) {
                Button(
                    onClick = { showFingerSelector = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Registrar Huella")
                }
            }

            if (!allowFace && !allowFinger) {
                Text(
                    text = "Sin biometría disponible",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (showFingerSelector) {
            FingerSelectionDialog(
                user = user,
                onSelect = { fingerCode ->
                    onEnrollFinger(user, fingerCode)
                    showFingerSelector = false
                },
                onDismiss = { showFingerSelector = false }
            )
        }
    }
}

@Composable
fun FingerSelectionDialog(
    user: UserLocal,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Selecciona un dedo") },
        text = {
            Column {
                FingerButton("Pulgar derecho", "PD", onSelect)
                FingerButton("Índice derecho", "ID", onSelect)
                FingerButton("Pulgar izquierdo", "PI", onSelect)
                FingerButton("Índice izquierdo", "II", onSelect)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun FingerButton(label: String, code: String, onSelect: (String) -> Unit) {
    TextButton(onClick = { onSelect(code) }) {
        Text(label)
    }
}
