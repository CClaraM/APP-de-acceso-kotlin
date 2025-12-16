package com.dcl.accessapp.ui.operation
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.dcl.accessapp.ui.components.camera.CameraPreviewSurface
import com.dcl.accessapp.ui.components.face.FaceGuideOverlay
import com.dcl.accessapp.ui.components.StatusBox


@Composable
fun OperationScreen() {

    val context = LocalContext.current

    var faceDetected by remember { mutableStateOf(false) }
    var faceCentered by remember { mutableStateOf(false) }
    var userRecognized by remember { mutableStateOf<String?>(null) }

    // Atenuar pantalla si está idle
    var dimmed by remember { mutableStateOf(false) }

    // Cámara
    Box(modifier = Modifier.fillMaxSize()) {

        CameraPreviewSurface(
            //onFrame = { frame ->
            // TODO: Detection here
            // faceDetected = true/false
            // faceCentered = state
            // userRecognized = userId
            //}
        )

        // Overlay only if face detected
        if (faceDetected) {
            FaceGuideOverlay(
                centered = faceCentered
            )
        }

        // Estado de UI
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {

            if (userRecognized != null) {
                StatusBox(text = "Usuario detectado: $userRecognized")
            }
            else if (faceDetected && !faceCentered) {
                StatusBox(text = "Acércate un poco más")
            }
            else if (faceDetected && faceCentered) {
                StatusBox(text = "Capturando...")
            }
            else {
                StatusBox(text = "Pone tu rostro o dedo para acceder")
            }
        }
    }
}
