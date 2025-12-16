package com.dcl.accessapp.ui.components.camera

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment

@Composable
fun CameraPreviewSurface(
    //onFrame: (ImageFrame) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black)
    ) {
        // TODO CameraX integration
        Text(
            text = "Camera Loading...",
            color = Color.White,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
