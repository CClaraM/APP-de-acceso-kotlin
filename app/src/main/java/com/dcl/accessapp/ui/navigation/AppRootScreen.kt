package com.dcl.accessapp.ui.navigation


import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.produceState
import com.dcl.accessapp.ui.enrollment.EnrollmentHybridScreen
import com.dcl.accessapp.ui.auth.PinAuthSheet
import com.dcl.accessapp.ui.enrollment.EnrollmentUserListScreen
import com.dcl.accessapp.data.db.AppDatabase
import com.dcl.accessapp.ui.operation.OperationScreen
import com.dcl.accessapp.data.secure.SecureStorage
import com.dcl.accessapp.data.storage.FingerprintDevice
import com.dcl.accessapp.ui.enrollment.viewmodel.EnrollmentMode

@Composable
fun AppRootScreen() {

    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)

    val config = remember { SecureStorage.loadConfig(context) }
    val cameraUse = config?.cameraUse ?: "none"
    val fingerprintDevice = config?.fingerprint ?: FingerprintDevice.none

    // Detecta si hay biometría de instructor (bloque suspend → OK con Room)
    val instructorHasBiometry by produceState(initialValue = false) {
        value = db.userDao().existsInstructorWithBiometry()
    }

    // Cuando cambia instructorHasBiometry, reseteamos la pantalla inicial
    val startScreen: AppScreen =
        if (instructorHasBiometry) AppScreen.Operation
        else AppScreen.PinAuth

    var currentScreen by remember(instructorHasBiometry) {
        mutableStateOf<AppScreen>(startScreen)
    }

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
    }

    when (val screen = currentScreen) {

        is AppScreen.PinAuth -> {
            PinAuthSheet(
                onSuccess = { navigateTo(AppScreen.EnrollmentUserList) },
                onCancel = {
                    // Podrías cerrar app o ir a Operation si quieres
                }
            )
        }

        is AppScreen.EnrollmentUserList -> {
            EnrollmentUserListScreen(
                cameraUse = cameraUse,
                fingerprintDevice = fingerprintDevice,
                onEnrollFace = { user ->
                    navigateTo(
                        AppScreen.EnrollmentHybrid(
                            user = user,
                            mode = EnrollmentMode.FACE_ONLY
                        )
                    )
                },
                onEnrollFinger = { user, _ ->
                    navigateTo(
                        AppScreen.EnrollmentHybrid(
                            user = user,
                            mode = EnrollmentMode.FINGER_ONLY
                        )
                    )
                }
            )
        }

        is AppScreen.EnrollmentHybrid -> {
            EnrollmentHybridScreen(
                user = screen.user,
                mode = screen.mode,
                cameraUse = cameraUse,
                fingerprintDevice = fingerprintDevice,
                onCompleted = {
                    navigateTo(AppScreen.EnrollmentUserList)
                },
                onCancel = {
                    navigateTo(AppScreen.EnrollmentUserList)
                }
            )
        }

        is AppScreen.Operation -> {
            OperationScreen()
        }
    }
}
