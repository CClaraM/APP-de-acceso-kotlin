package com.dcl.accessapp.ui.enrollment.face

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FaceEnrollmentController {

    private val scope = CoroutineScope(Dispatchers.Default)

    private val _state = MutableStateFlow(FaceEnrollmentState())
    val state: StateFlow<FaceEnrollmentState> = _state.asStateFlow()

    private var timeoutJob: Job? = null

    fun onFaceDetected() {
        val step = _state.value.faceStep
        if (step == FaceEnrollmentStep.WAITING) {
            moveToCapture1()
        }
    }

    fun onCaptureCompleted() {
        when (_state.value.faceStep) {
            FaceEnrollmentStep.CAPTURE_1 -> moveToMoveBack()
            FaceEnrollmentStep.CAPTURE_2 -> finish()
            else -> Unit
        }
    }

    fun cancel() {
        timeoutJob?.cancel()
        _state.value = FaceEnrollmentState(faceStep = FaceEnrollmentStep.CANCELLED)
    }

    private fun moveToCapture1() {
        _state.value = FaceEnrollmentState(faceStep = FaceEnrollmentStep.CAPTURE_1)
        startTimeout()
    }

    private fun moveToMoveBack() {
        _state.value = FaceEnrollmentState(faceStep = FaceEnrollmentStep.MOVE_BACK)
        scope.launch {
            delay(1200)
            _state.value = FaceEnrollmentState(faceStep = FaceEnrollmentStep.CAPTURE_2)
        }
    }

    private fun finish() {
        timeoutJob?.cancel()
        _state.value = FaceEnrollmentState(
            faceStep = FaceEnrollmentStep.COMPLETED
        )
    }

    private fun startTimeout() {
        timeoutJob?.cancel()
        timeoutJob = scope.launch {
            delay(8_000)
            _state.value = FaceEnrollmentState(faceStep = FaceEnrollmentStep.TIMEOUT)
        }
    }
}
