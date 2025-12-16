package com.dcl.accessapp.ui.enrollment.state

data class FaceCaptureState(
    val aligned: Boolean = false,
    val distanceOk: Boolean = false,
    val captureInProgress: Boolean = false,
    val captureDone: Boolean = false
)