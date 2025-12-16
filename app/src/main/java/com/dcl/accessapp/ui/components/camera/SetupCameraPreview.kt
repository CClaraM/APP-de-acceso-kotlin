package com.dcl.accessapp.ui.components.camera

import android.content.Context
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.view.TextureView
import android.view.ViewGroup
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext

@Composable
fun CameraPreviewRotatable(
    cameraId: String,
    rotationDegrees: Int,
    flipHorizontal: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Mantener referencias vivas para cerrarlas después
    var cameraDevice: CameraDevice? by remember { mutableStateOf(null) }
    var captureSession: CameraCaptureSession? by remember { mutableStateOf(null) }

    key(cameraId) {
        AndroidView(
            modifier = modifier.graphicsLayer {
                rotationZ = rotationDegrees.toFloat()
                scaleX = if (flipHorizontal) -1f else 1f
            },
            factory = { ctx ->
                val texture = TextureView(ctx)

                texture.layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                val cameraManager = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager

                texture.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(
                        surface: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        try {
                            val cameraDeviceCallback = object : CameraDevice.StateCallback() {
                                override fun onOpened(camera: CameraDevice) {
                                    val surface = android.view.Surface(texture.surfaceTexture)

                                    val captureRequest =
                                        camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
                                    captureRequest.addTarget(surface)

                                    camera.createCaptureSession(
                                        listOf(surface),
                                        object : CameraCaptureSession.StateCallback() {
                                            override fun onConfigured(session: CameraCaptureSession) {
                                                session.setRepeatingRequest(
                                                    captureRequest.build(),
                                                    null, null
                                                )
                                            }

                                            override fun onConfigureFailed(session: CameraCaptureSession) {}
                                        },
                                        null
                                    )
                                }

                                override fun onDisconnected(camera: CameraDevice) {
                                    camera.close()
                                }

                                override fun onError(camera: CameraDevice, error: Int) {
                                    camera.close()
                                }
                            }

                            cameraManager.openCamera(cameraId, cameraDeviceCallback, null)

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean = true
                }

                texture
            },
            update = {
                // cambios en rotación/flip aplican sin recargar cámara
            }
        )

        // 🔥 CERRAR CÁMARA AUTOMÁTICAMENTE CUANDO EL COMPOSABLE SE DESTRUYE
        DisposableEffect(Unit) {
            onDispose {
                try {
                    captureSession?.close()
                    cameraDevice?.close()
                } catch (_: Exception) {}
            }
        }
    }
}
