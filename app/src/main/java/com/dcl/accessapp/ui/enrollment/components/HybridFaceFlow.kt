package com.dcl.accessapp.ui.enrollment.components

import androidx.compose.runtime.Composable
import com.dcl.accessapp.ui.enrollment.face.FaceEnrollmentStep
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import com.dcl.facesdk.FaceSdk
import androidx.camera.core.ImageCapture
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import kotlin.coroutines.cancellation.CancellationException
import com.dcl.accessapp.ui.enrollment.camera.captureHDPhotoSuspend

@Composable
fun HybridFaceFlow(
    faceStep: FaceEnrollmentStep,
    rotation: Int,
    onEmbeddingCaptured: (FloatArray) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current

    // CameraX: ImageCapture depende de la rotación
    val imageCapture = remember(rotation) {
        ImageCapture.Builder()
            .setTargetRotation(rotation)
            .build()
    }

    // SDK (NO se modifica)
    val faceSdk = remember {
        FaceSdk(context.applicationContext)
    }

    DisposableEffect(Unit) {
        onDispose { faceSdk.close() }
    }

    when (faceStep) {

        FaceEnrollmentStep.CAPTURE_1,
        FaceEnrollmentStep.CAPTURE_2 -> {

            LaunchedEffect(faceStep) {
                try {
                    // 1️⃣ Captura foto HD (wrapper suspend de TU app)
                    val bitmap = captureHDPhotoSuspend(
                        context = context,
                        imageCapture = imageCapture
                    )

                    // 2️⃣ Procesar foto con el SDK (suspend OK)
                    val result = faceSdk.processPhoto(bitmap)

                    // 3️⃣ Entregar embedding al ViewModel
                    val embedding = result?.embedding
                    if (embedding != null) {
                        onEmbeddingCaptured(embedding)
                    } else {
                        onCancel()
                    }

                } catch (e: CancellationException) {
                    // normal cuando Compose cancela el efecto
                } catch (e: Exception) {
                    onCancel()
                }
            }

            LoadingOverlay("Capturando rostro…")
        }

        FaceEnrollmentStep.MOVE_BACK -> {
            InstructionOverlay("Aléjese un poco")
        }

        FaceEnrollmentStep.PROCESSING -> {
            LoadingOverlay("Procesando…")
        }

        FaceEnrollmentStep.TIMEOUT,
        FaceEnrollmentStep.CANCELLED -> {
            onCancel()
        }

        else -> Unit
    }
}

