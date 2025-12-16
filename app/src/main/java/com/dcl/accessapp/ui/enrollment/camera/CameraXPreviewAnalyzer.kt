package com.dcl.accessapp.ui.enrollment.camera

import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

@Composable
fun CameraXPreviewAnalyzer(
    modifier: Modifier = Modifier,
    cameraSelector: CameraSelector,
    targetRotation: Int? = null,
    onPreviewReady: (PreviewView) -> Unit = {},
    onImageCaptureReady: (ImageCapture) -> Unit = {},
    onFrame: (ImageProxy) -> Unit,
) {
    val lifecycle = LocalLifecycleOwner.current

    AndroidView(modifier = modifier, factory = { context ->

        val previewView = PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().apply {
                setSurfaceProvider(previewView.surfaceProvider)
            }

            val analysis = ImageAnalysis.Builder()
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build().apply {
                    setAnalyzer(ContextCompat.getMainExecutor(context)) { proxy ->
                        onFrame(proxy)
                    }
                }

            val imageCaptureBuilder = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)

            if (targetRotation != null) imageCaptureBuilder.setTargetRotation(targetRotation)

            val imageCapture = imageCaptureBuilder.build()

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycle,
                cameraSelector,
                preview,
                analysis,
                imageCapture
            )

            onImageCaptureReady(imageCapture)

        }, ContextCompat.getMainExecutor(context))

        onPreviewReady(previewView)
        previewView
    })
}
