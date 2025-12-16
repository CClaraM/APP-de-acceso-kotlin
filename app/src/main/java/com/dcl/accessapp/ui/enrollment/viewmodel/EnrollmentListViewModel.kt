package com.dcl.accessapp.ui.enrollment.viewmodel

import androidx.lifecycle.ViewModel
import com.dcl.accessapp.data.db.AppDatabase

class EnrollmentListViewModel(
    db: AppDatabase
) : ViewModel() {

    val usersNeedingBiometrics =
        db.userDao().observeUsersNeedingBiometrics()
}