package  com.dcl.accessapp.ui.enrollment.state

data class EnrollmentHybridState(
    val selectedFinger: String? = null,
    val faceCaptured: Boolean = false,
    val fingerprintCaptured: Boolean = false,
    val faceEmbedding: FloatArray? = null,
    val fingerTemplate: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val completed: Boolean = false,

    // Nueva propiedad para la rotación de la imagen (si es necesario)
    val rotationAngle: Float = 0f // Rango de rotación si se necesita ajustar la imagen
) {
    fun canSave(
        allowFace: Boolean,
        allowFinger: Boolean
    ): Boolean {
        return (faceCaptured || !allowFace) &&
                (fingerprintCaptured || !allowFinger)
    }

    // Nuevo método para verificar si la rotación es adecuada o si es necesario ajustar antes de procesar
    fun needsRotation() : Boolean {
        return rotationAngle != 0f
    }
}
