package com.dcl.accessapp.util

import com.dcl.accessapp.data.storage.RotationC

fun RotationC.toDegrees(): Int = when (this) {
    RotationC.none -> 0
    RotationC.R90 -> 90
    RotationC.R180 -> 180
    RotationC.R270 -> 270
}