package com.dcl.accessapp.ui.enrollment

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.dcl.accessapp.ui.enrollment.viewmodel.EnrollmentHybridViewModel
import com.dcl.accessapp.ui.enrollment.face.FaceEnrollmentStep
import com.dcl.accessapp.ui.enrollment.components.FacePreviewSection
import com.dcl.accessapp.ui.enrollment.components.HybridFaceFlow

@Composable
fun EnrollmentHybridScreen(
    viewModel: EnrollmentHybridViewModel,
    onCompleted: () -> Unit,
    onCancel: () -> Unit
) {
    val faceState by viewModel.faceState.collectAsState()
    val context = LocalContext.current
    val rotation = context.resources.configuration.orientation

    // =========================
    // Finalización automática
    // =========================
    LaunchedEffect(faceState.faceStep) {
        if (faceState.faceStep == FaceEnrollmentStep.COMPLETED) {
            onCompleted()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Enrolamiento biométrico",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        // ========= PREVIEW =========
        FacePreviewSection(
            rotation = rotation,
            onFaceDetected = {
                viewModel.onPreviewFaceDetected()
            },
            onFaceLost = {},
            onCancel = onCancel
        )

        Spacer(Modifier.height(12.dp))

        // ========= FACE FLOW =========
        HybridFaceFlow(
            faceStep = faceState.faceStep,
            rotation = rotation,
            onEmbeddingCaptured = viewModel::onFaceEmbeddingCaptured,
            onCancel = onCancel
        )

        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}

