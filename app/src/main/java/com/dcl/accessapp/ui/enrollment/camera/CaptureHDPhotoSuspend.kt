package com.dcl.accessapp.ui.enrollment.camera
import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.ImageCapture
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

suspend fun captureHDPhotoSuspend(
    context: Context,
    imageCapture: ImageCapture
): Bitmap = suspendCancellableCoroutine { cont ->

    captureHDPhoto(
        context = context,
        imageCapture = imageCapture
    ) { bitmap ->
        if (cont.isActive) {
            cont.resume(bitmap)
        }
    }
}
