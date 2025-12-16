package com.dcl.accessapp.util

import android.util.Base64
import java.nio.ByteBuffer
import java.nio.ByteOrder

fun FloatArray.toBase64(): String {
    val buffer = ByteBuffer.allocate(4 * size).order(ByteOrder.LITTLE_ENDIAN)
    for (f in this) {
        buffer.putFloat(f)
    }
    return Base64.encodeToString(buffer.array(), Base64.NO_WRAP)
}
