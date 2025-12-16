package com.dcl.accessapp.ui.enrollment.face

enum class FaceEnrollmentStep {
    WAITING,
    CAPTURE_1,
    MOVE_BACK,
    CAPTURE_2,
    PROCESSING,
    COMPLETED,
    TIMEOUT,
    CANCELLED
}