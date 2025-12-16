package com.dcl.accessapp.hardware.camera

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager

object CameraUtils {
    /**
     * Retorna la lista de cámaras del dispositivo + "none"
     */
    fun getAvailableCameras(context: Context): List<String> {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

        return try {
            cameraManager.cameraIdList.toList() + "none"
        } catch (e: Exception) {
            listOf("none")
        }
    }

    fun getCameraLabel(context: Context, cameraId: String): String {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

        return try {
            val characteristics = manager.getCameraCharacteristics(cameraId)

            val facing = characteristics.get(CameraCharacteristics.LENS_FACING)

            val facingLabel = when (facing) {
                CameraCharacteristics.LENS_FACING_FRONT -> "Frontal"
                CameraCharacteristics.LENS_FACING_BACK -> "Trasera"
                CameraCharacteristics.LENS_FACING_EXTERNAL -> "Externa"
                else -> "Unknown"
            }

            "Camera $cameraId ($facingLabel)"

        } catch (e: Exception) {
            "Camera $cameraId"
        }
    }
}