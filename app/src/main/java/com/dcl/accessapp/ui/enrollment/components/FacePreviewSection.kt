package com.dcl.accessapp.ui.enrollment.components


import androidx.compose.foundation.layout.*

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

import com.dcl.accessapp.ui.enrollment.camera.CameraPreview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize

import com.dcl.facesdk.FaceSdk

@Composable
fun FacePreviewSection(
    faceSdk: FaceSdk,
    isFrontCamera: Boolean,
    onFaceDetected: () -> Unit,
    onFaceLost: () -> Unit,
    onCancel: () -> Unit
) {
    // =========================
    // Configuración estabilidad
    // =========================
    val requiredStableFrames = 5

    var stableFrames by remember { mutableStateOf(0) }
    var facePresent by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        CameraPreview(
            faceSdk = faceSdk,
            isFrontCamera = isFrontCamera,
            onPreviewUpdate = { aligned, spoofOk ->

                if (aligned && spoofOk) {
                    stableFrames++

                    if (!facePresent && stableFrames >= requiredStableFrames) {
                        facePresent = true
                        onFaceDetected()
                    }

                } else {
                    if (facePresent) {
                        facePresent = false
                        onFaceLost()
                    }
                    stableFrames = 0
                }
            }
        )
    }
}

