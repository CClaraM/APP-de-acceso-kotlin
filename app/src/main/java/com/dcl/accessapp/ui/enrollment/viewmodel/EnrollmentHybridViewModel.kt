package com.dcl.accessapp.ui.enrollment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dcl.accessapp.data.dao.BiometriaDao
import com.dcl.accessapp.data.entities.BiometricLocal
import com.dcl.accessapp.data.entities.UserLocal
import com.dcl.accessapp.ui.enrollment.face.FaceEnrollmentController
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import android.util.Base64
import com.dcl.accessapp.ui.enrollment.face.FaceEnrollmentState

class EnrollmentHybridViewModel(
    private val biometriaDao: BiometriaDao,
    private val user: UserLocal,
    private val faceController: FaceEnrollmentController
) : ViewModel() {

    // =========================
    // Estado facial (controller)
    // =========================
    val faceState: StateFlow<FaceEnrollmentState> =
        faceController.state

    // =========================
    // Buffer temporal (2 capturas)
    // =========================
    private val faceEmbeddings = mutableListOf<FloatArray>()

    // =========================
    // Eventos desde Preview
    // =========================
    fun onPreviewFaceDetected() {
        faceController.onFaceDetected()
    }

    // =========================
    // Evento desde HybridFaceFlow
    // =========================
    fun onFaceEmbeddingCaptured(embedding: FloatArray) {
        viewModelScope.launch {

            // 1️⃣ Guardar en buffer
            faceEmbeddings.add(embedding)

            // 2️⃣ Cuando hay 2 capturas → persistir
            if (faceEmbeddings.size == 2) {

                val finalEmbedding = averageEmbeddings(
                    faceEmbeddings[0],
                    faceEmbeddings[1]
                )

                val embeddingBase64 = floatArrayToBase64(finalEmbedding)

                biometriaDao.insert(
                    BiometricLocal(
                        idUsuario = user.idUsuario,
                        version = 1,
                        embedding = embeddingBase64,
                        pendingUpload = true,
                        lastUploadAt = null
                    )
                )

                faceEmbeddings.clear()
            }

            // 3️⃣ Avisar al controller (SIGUIENTE PASO)
            faceController.onCaptureCompleted()
        }
    }

    override fun onCleared() {
        super.onCleared()
        faceController.cancel()
    }

    // =========================
    // Helpers
    // =========================
    private fun averageEmbeddings(a: FloatArray, b: FloatArray): FloatArray =
        FloatArray(a.size) { i -> (a[i] + b[i]) / 2f }

    private fun floatArrayToBase64(arr: FloatArray): String {
        val buffer = ByteBuffer
            .allocate(arr.size * 4)
            .order(ByteOrder.LITTLE_ENDIAN)

        arr.forEach { buffer.putFloat(it) }

        return Base64.encodeToString(
            buffer.array(),
            Base64.NO_WRAP
        )
    }
}
