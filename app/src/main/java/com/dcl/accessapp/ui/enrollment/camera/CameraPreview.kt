package com.dcl.accessapp.ui.enrollment.camera

import android.util.Size
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.dcl.facesdk.FaceSdk
import com.dcl.facesdk.FaceSdkResult
import kotlinx.coroutines.launch
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.cancel

@Composable
fun CameraPreview(
    faceSdk: FaceSdk,
    isFrontCamera: Boolean,
    modifier: Modifier = Modifier,
    onPreviewUpdate: (aligned: Boolean, spoofOk: Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {

        CameraXPreviewAnalyzer(
            modifier = Modifier.fillMaxSize(),
            onFrame = { image: ImageProxy ->
                scope.launch(Dispatchers.Default) {
                    try {
                        val res = faceSdk.analyzeFrame(
                            imageProxy = image,
                            isFrontCamera = isFrontCamera,
                            doSpoof = true,
                            doEmbedding = false
                        )

                        onPreviewUpdate(
                            res.isAligned,
                            !res.isSpoof
                        )
                    } catch (_: Exception) {
                        // silencioso
                    } finally {
                        image.close()
                    }
                }
            }
        )
    }
}


