package com.dcl.accessapp.data.storage

enum class FingerprintDevice {
    none,
    AS608,
    R307,
    //URU4500
}

enum class BoardType{
    none,
    USBBoard,
    RS232Board
}
enum class CommType {
    UART,
    USB,
    none
}

enum class RotationC {
    none,
    R90,
    R180,
    R270
}

enum class WorkMode {
    STANDALONE,
    ONLINE
}

// Tabla de compatibilidad
private val compatibility = mapOf(
    FingerprintDevice.none to listOf(CommType.none),
    FingerprintDevice.AS608 to listOf(CommType.UART, CommType.USB),
    FingerprintDevice.R307 to listOf(CommType.UART, CommType.USB),
)

data class AppConfig(
    val fingerprint: FingerprintDevice,
    val fingerType: CommType? = null,
    val ioBoard: BoardType? = null,
    val cameraUse: String = "none",
    val rotationCamera: RotationC? = null,
    val imgFlipCamera: Boolean = false,
    val lightIR: Boolean = false,
    val workMode: WorkMode? = null,
    val server: String = "none",
    val port: String = "none",
    val tst_pin: String = "none",
    val device_id: String = "none",
    val enableLogs: Boolean = true,
    val centroFormacion: String = "none",
    val ambiente: String = "none",
    val ambiente_id: String ="none",
    val regional: String = "none"
){
    // Auto selección del tipo correcto
    val finalFingerType: CommType =
        fingerType?.takeIf { it in compatibility[fingerprint]!! }
            ?: compatibility[fingerprint]!!.first()

    // Tipo de board validado
    val finalBoardType: BoardType =
        ioBoard ?: BoardType.none

    // Rotación final validada
    val finalRotationC: RotationC =
        rotationCamera ?: RotationC.none

    // Modo de trabajo por defecto
    val finalWorkMode: WorkMode =
        workMode ?: WorkMode.STANDALONE
}




