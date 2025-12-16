package com.dcl.accessapp.util

fun formatTSTForDisplay(raw: String): String {
    val clean = raw.replace("-", "").take(12).uppercase()
    return buildString {
        clean.forEachIndexed { index, c ->
            append(c)
            if (index == 3 || index == 7) append('-')
        }
    }
}

fun sanitizeTST(raw: String): String {
    return raw.replace("-", "").uppercase()
}