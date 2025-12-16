package com.dcl.accessapp.hardware.camera

import android.view.Surface
import com.dcl.accessapp.data.storage.RotationC

fun RotationC.toSurfaceRotation(): Int = when (this) {
    RotationC.none -> Surface.ROTATION_0
    RotationC.R90 -> Surface.ROTATION_90
    RotationC.R180 -> Surface.ROTATION_180
    RotationC.R270 -> Surface.ROTATION_270
}
