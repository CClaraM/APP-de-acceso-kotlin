package com.dcl.accessapp.ui.components.face

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
@Composable
fun FaceGuideOverlay(centered: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = Color.Black.copy(alpha = if (centered) 0.1f else 0.3f)
            )
    )
}
