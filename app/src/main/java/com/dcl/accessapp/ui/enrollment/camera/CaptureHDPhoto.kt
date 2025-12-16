package com.dcl.accessapp.ui.enrollment.camera

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import com.dcl.facesdk.utils.decodeFileRespectExif
import java.io.File
import java.util.concurrent.Executors

/**
 * Captura una foto HD real desde ImageCapture y la entrega como Bitmap corregido por EXIF.
 * - Corrige rotación (especialmente cámaras frontales Samsung, Xiaomi, etc.)
 * - Mantiene resolución y color original
 */
fun captureHDPhoto(
    context: Context,
    imageCapture: ImageCapture,
    onCaptured: (Bitmap) -> Unit
) {
    val file = File.createTempFile("face_capture_", ".jpg", context.cacheDir)
    val options = ImageCapture.OutputFileOptions.Builder(file).build()

    imageCapture.takePicture(
        options,
        Executors.newSingleThreadExecutor(),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                try {
                    val corrected = decodeFileRespectExif(file.absolutePath)
                    onCaptured(corrected)
                } catch (e: Exception) {
                    Log.e("HD-CAPTURE", "Decode error: ${e.message}")
                }
            }

            override fun onError(exc: ImageCaptureException) {
                Log.e("HD-CAPTURE", "Capture error: ${exc.message}")
            }
        }
    )
}