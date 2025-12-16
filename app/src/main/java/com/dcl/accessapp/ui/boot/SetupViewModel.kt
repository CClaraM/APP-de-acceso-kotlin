package com.dcl.accessapp.ui.boot

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dcl.accessapp.data.remote.RetrofitClient
import com.dcl.accessapp.data.secure.DeviceAuthService
import com.dcl.accessapp.data.secure.SecureStorage
import com.dcl.accessapp.data.storage.AppConfig
import com.dcl.accessapp.data.storage.BoardType
import com.dcl.accessapp.data.storage.CommType
import com.dcl.accessapp.data.storage.FingerprintDevice
import com.dcl.accessapp.data.storage.RotationC
import com.dcl.accessapp.data.storage.WorkMode
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class SetupViewModel : ViewModel() {

    // ---------------------------------------------------------
    // CONFIGURACIÓN GENERAL
    // ---------------------------------------------------------

    private var _workMode: WorkMode by mutableStateOf(WorkMode.STANDALONE)
    val workMode: WorkMode get() = _workMode
    fun setWorkMode(v: WorkMode) { _workMode = v }

    private  var _device_id: String by mutableStateOf("")
    val device_id: String get() = _device_id
    //fun setDevice_id(v: String) {_device_id = v}

    private  var _id_ambiente: String by mutableStateOf("")
    val  id_ambiente: String get() = _id_ambiente
    fun setAmbiente(v: String) {_id_ambiente = v}

    private var _server: String by mutableStateOf("")
    val server: String get() = _server
    fun setServer(v: String) { _server = v }

    private var _port: String by mutableStateOf("")
    val port: String get() = _port
    fun setPort(v: String) { _port = v }

    private var _tst: String by mutableStateOf("")
    val tst: String get() = _tst
    fun setTst(v: String) { _tst = v }

    // ---------------------------------------------------------
    // HARDWARE
    // ---------------------------------------------------------

    private var _fingerprint: FingerprintDevice by mutableStateOf(FingerprintDevice.none)
    val fingerprint: FingerprintDevice get() = _fingerprint
    fun setFingerprint(v: FingerprintDevice) { _fingerprint = v }

    private var _fingerType: CommType by mutableStateOf(CommType.none)
    val fingerType: CommType get() = _fingerType
    fun setFingerType(v: CommType) { _fingerType = v }

    private var _ioBoard: BoardType by mutableStateOf(BoardType.none)
    val ioBoard: BoardType get() = _ioBoard
    fun setIoBoard(v: BoardType) { _ioBoard = v }

    private var _cameraUse: String by mutableStateOf("none")
    val cameraUse: String get() = _cameraUse
    fun setCameraUse(v: String) { _cameraUse = v }

    private var _rotationCamera: RotationC by mutableStateOf(RotationC.none)
    val rotationCamera: RotationC get() = _rotationCamera
    fun setRotationCamera(v: RotationC) { _rotationCamera = v }

    private var _imgFlipCamera: Boolean by mutableStateOf(false)
    val imgFlipCamera: Boolean get() = _imgFlipCamera
    fun setImgFlipCamera(v: Boolean) { _imgFlipCamera = v }

    private var _lightIR: Boolean by mutableStateOf(false)
    val lightIR: Boolean get() = _lightIR
    fun setLightIR(v: Boolean) { _lightIR = v }

    // ---------------------------------------------------------
    // ENABLE LOGS
    // ---------------------------------------------------------
    private var _enableLogs: Boolean by mutableStateOf(true)
    val enableLogs: Boolean get() = _enableLogs

    fun setEnableLogs(v: Boolean) {
        _enableLogs = v
    }

    // ---------------------------------------------------------
    // ESTADO DE LA UI
    // ---------------------------------------------------------

    var loading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    // ---------------------------------------------------------
    // VALIDACIÓN RÁPIDA
    // ---------------------------------------------------------

    fun canSave(): Boolean {
        if (workMode == WorkMode.ONLINE) {
            if (server.isBlank() || port.isBlank() || tst.isBlank()) return false
        }
        return true
    }

    // ---------------------------------------------------------
    // MÉTODO PRINCIPAL: GUARDAR + REGISTRAR DISPOSITIVO
    // ---------------------------------------------------------

    fun registerAndSave(context: Context, onDone: () -> Unit) {
        viewModelScope.launch {

            // Validación inicial
            if (!canSave()) {
                errorMessage = "Complete todos los campos requeridos."
                return@launch
            }

            loading = true
            errorMessage = null

            try {
                // ------------------------------------------
                // 1) Construir AppConfig con los valores del VM
                // ------------------------------------------
                val config = AppConfig(
                    fingerprint = fingerprint,
                    fingerType = fingerType,
                    ioBoard = ioBoard,
                    cameraUse = cameraUse,
                    rotationCamera = rotationCamera,
                    imgFlipCamera = imgFlipCamera,
                    lightIR = lightIR,
                    workMode = workMode,
                    server = server,
                    port = port,
                    tst_pin = tst,
                    enableLogs = enableLogs,
                    device_id = "none",   // se actualiza tras el registro online
                    ambiente_id = id_ambiente
                )

                var ok = true

                // ------------------------------------------
                // 2) REGISTRO ONLINE (si aplica)
                // ------------------------------------------
                if (workMode == WorkMode.ONLINE) {

                    // 1. Actualizar Retrofit antes de hacer cualquier request
                    RetrofitClient.updateBaseUrl(server, port)
                    // 2. Registrar dispositivo
                    ok = DeviceAuthService.registerDevice(
                        context = context,
                        config = config,
                        tst = tst.trim()
                    )

                    if (!ok) {
                        errorMessage = "Error al registrar con el servidor."
                        loading = false
                        return@launch
                    }
                }

                // ------------------------------------------
                // 3) Guardar configuración local SIEMPRE
                // (tanto en ONLINE como en STANDALONE)
                // ------------------------------------------
                //SecureStorage.saveConfig(context, config)
                // Recuperar el ID recién guardado en SecureStorage
                val newDeviceId = SecureStorage.getDeviceId(context) ?: "none"
                SecureStorage.saveConfig(
                    context,
                    config.copy(device_id = newDeviceId)
                )

                loading = false
                onDone()

            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = e.message ?: "Error desconocido"
                loading = false
            }
        }
    }

}