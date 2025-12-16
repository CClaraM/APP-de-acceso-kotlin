package com.dcl.accessapp.ui.navigation

import com.dcl.accessapp.data.entities.UserLocal
import com.dcl.accessapp.ui.enrollment.viewmodel.EnrollmentMode

sealed class AppScreen {
    //data object PinAuth : AppScreen()
    //data object EnrollmentUserList : AppScreen()

    object PinAuth : AppScreen()
    object EnrollmentUserList : AppScreen()
    object Operation : AppScreen()
    data class EnrollmentHybrid(
        val user: UserLocal,
        val mode: EnrollmentMode
    ) : AppScreen()

    //data object Operation : AppScreen()
}