package com.dcl.accessapp.ui.enrollment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import com.dcl.accessapp.data.storage.FingerprintDevice
import com.dcl.accessapp.data.entities.UserLocal
import com.dcl.accessapp.ui.enrollment.components.UserBiometricItem
import androidx.compose.ui.platform.LocalContext
import com.dcl.accessapp.data.db.AppDatabase
import com.dcl.accessapp.ui.enrollment.viewmodel.EnrollmentListViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EnrollmentUserListScreen(
    cameraUse: String,
    fingerprintDevice: FingerprintDevice,
    onEnrollFace: (UserLocal) -> Unit,
    onEnrollFinger: (UserLocal, String) -> Unit
) {
    // =========================
    // Device capability
    // =========================
    val allowFace = cameraUse != "none"
    val allowFinger = fingerprintDevice != FingerprintDevice.none

    // =========================
    // ViewModel
    // =========================
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }

    val viewModel: EnrollmentListViewModel = viewModel {
        EnrollmentListViewModel(db)
    }

    val users by viewModel.usersNeedingBiometrics.collectAsState(initial = emptyList())

    // =========================
    // UI
    // =========================
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Usuarios pendientes de enrolamiento",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(16.dp))

        if (users.isEmpty()) {
            Text(
                text = "No hay usuarios pendientes",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn {
                items(users) { user ->
                    UserBiometricItem(
                        user = user,
                        allowFace = allowFace,
                        allowFinger = allowFinger,
                        onEnrollFace = onEnrollFace,
                        onEnrollFinger = onEnrollFinger
                    )
                    Divider()
                }
            }
        }
    }
}
