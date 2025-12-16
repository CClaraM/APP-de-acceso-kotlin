// SetupScreen.kt
package com.dcl.accessapp.ui.setup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dcl.accessapp.util.toDegrees
import com.dcl.accessapp.data.storage.BoardType
import com.dcl.accessapp.data.storage.CommType
import com.dcl.accessapp.data.storage.FingerprintDevice
import com.dcl.accessapp.data.storage.RotationC
import com.dcl.accessapp.data.storage.WorkMode
import com.dcl.accessapp.ui.boot.SetupViewModel
import com.dcl.accessapp.ui.components.DropdownEnum
import com.dcl.accessapp.ui.components.camera.CameraPreviewRotatable
import com.dcl.accessapp.hardware.camera.CameraUtils

@Composable
fun SetupScreen(onComplete: () -> Unit) {

    val vm: SetupViewModel = viewModel()
    val context = LocalContext.current
    val cameras = remember { CameraUtils.getAvailableCameras(context) }

    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.Top
    ) {

        Text("Configuración", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(20.dp))

        // ---------------- FINGERPRINT ----------------
        DropdownEnum(
            title = "Fingerprint Device",
            items = FingerprintDevice.values().toList(),
            selected = vm.fingerprint,
            onSelect = { vm.setFingerprint(it) }
        )

        Spacer(Modifier.height(14.dp))

        DropdownEnum(
            title = "Finger Type",
            items = CommType.values().toList(),
            selected = vm.fingerType,
            onSelect = { vm.setFingerType(it) }
        )

        Spacer(Modifier.height(14.dp))

        // ---------------- Cámara ----------------
        DropdownEnum(
            title = "Cámara",
            selected = vm.cameraUse,
            items = cameras,
            displayMapper = { id ->
                if (id == "none") "none"           // 👈 sin “Camera”
                else CameraUtils.getCameraLabel(context, id)
            },
            onSelect = { vm.setCameraUse(it) }
        )
        Spacer(Modifier.height(14.dp))

        if (vm.cameraUse != "none") {

            CameraPreviewRotatable(
                cameraId = vm.cameraUse,
                rotationDegrees = vm.rotationCamera.toDegrees(),
                flipHorizontal = vm.imgFlipCamera,
                modifier = Modifier.size(180.dp)
            )

            // ROTACIÓN
            Text("Rotación")
            DropdownEnum(
                title = "Rotation",
                selected = vm.rotationCamera.name,
                items = RotationC.values().map { it.name },
                onSelect = { vm.setRotationCamera(RotationC.valueOf(it)) }
            )
            Spacer(Modifier.height(16.dp))

            // FLIP IMAGE
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = vm.imgFlipCamera,
                    onCheckedChange = { vm.setImgFlipCamera(it) }
                )
                Text("Voltear imagen")
            }
            Spacer(Modifier.height(16.dp))

            // IR LIGHT
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = vm.lightIR,
                    onCheckedChange = { vm.setLightIR(it) }
                )
                Text("Luz IR")
            }
            Spacer(Modifier.height(20.dp))
        }


        // ---------------- BOARD TYPE ----------------
        DropdownEnum(
            title = "IO Board",
            items = BoardType.values().toList(),
            selected = vm.ioBoard,
            onSelect = { vm.setIoBoard(it) }
        )

        Spacer(Modifier.height(14.dp))

        // ---------------- WORK MODE ----------------
        DropdownEnum(
            title = "Modo de trabajo",
            items = WorkMode.values().toList(),
            selected = vm.workMode,
            onSelect = { vm.setWorkMode(it) }
        )

        Spacer(Modifier.height(20.dp))

        // ------------ SOLO SI ES ONLINE ------------
        if (vm.workMode == WorkMode.ONLINE) {

            OutlinedTextField(
                value = vm.server,
                onValueChange = { vm.setServer(it) },
                label = { Text("Servidor") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = vm.port,
                onValueChange = { vm.setPort(it) },
                label = { Text("Puerto") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = vm.tst,
                onValueChange = { vm.setTst(it) },
                label = { Text("TST (Token)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))
        }

        DropdownEnum(
            title = "Logs",
            selected = if (vm.enableLogs) "Enabled" else "Disabled",
            items = listOf("Enabled", "Disabled"),
            onSelect = { vm.setEnableLogs(it == "Enabled") }
        )
        Spacer(Modifier.height(20.dp))

        // ---------------- BOTÓN DE CONFIRMAR ----------------
        Button(
            onClick = {
                vm.registerAndSave(context) {
                    onComplete()
                }
            },
            enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (vm.loading) "Guardando..." else "Guardar configuración")
        }

        vm.errorMessage?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}