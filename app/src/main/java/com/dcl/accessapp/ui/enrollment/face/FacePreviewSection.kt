package com.dcl.accessapp.ui.enrollment.face

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.Text
import com.dcl.facesdk.FaceSdk
import androidx.camera.core.ImageCapture
import com.dcl.accessapp.data.storage.RotationC
import com.dcl.accessapp.hardware.camera.CameraSelectorUtils
import com.dcl.accessapp.ui.enrollment.camera.CameraXPreviewAnalyzer
import com.dcl.accessapp.hardware.camera.toSurfaceRotation
import com.dcl.accessapp.hardware.camera.CameraUtils
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun FacePreviewSection(
    cameraUse: String,
    rotationCamera: RotationC?,
    onPreviewUpdate: (aligned: Boolean, spoofOk: Boolean) -> Unit,
    onImageCaptureReady: (ImageCapture) -> Unit,
    onCancel: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (cameraUse == "none") {
        Text("No hay cámara configurada")
        return
    }

    val cameraSelector = remember(cameraUse) {
        CameraSelectorUtils.fromCameraId(cameraUse)
    }

    val faceSdk = remember {
        FaceSdk(context.applicationContext)
    }

    val isFrontCamera = remember(cameraUse) {
        CameraUtils.getCameraLabel(context, cameraUse)
            .contains("Frontal", ignoreCase = true)
    }

    DisposableEffect(Unit) {
        onDispose { faceSdk.close() }
    }

    CameraXPreviewAnalyzer(
        cameraSelector = cameraSelector,
        targetRotation = rotationCamera?.toSurfaceRotation(),
        onImageCaptureReady = onImageCaptureReady,
        onFrame = { proxy ->
            scope.launch {
                try {
                    val results = faceSdk.analyzeFrame(
                        image = proxy,
                        isFrontCamera = isFrontCamera,
                        doSpoof = true,
                        doEmbedding = false
                    )

                    if (results.isNotEmpty()) {
                        val first = results.first()

                        val aligned = (results.size == 1)
                        val spoofOk = first.spoof?.isLive == true

                        onPreviewUpdate(aligned, spoofOk)
                    } else {
                        onPreviewUpdate(false, false)
                    }

                } catch (_: Exception) {
                    onPreviewUpdate(false, false)
                } finally {
                    proxy.close()
                }
            }
        }

    )
}
