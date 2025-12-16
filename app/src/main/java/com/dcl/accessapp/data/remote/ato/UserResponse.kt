package com.dcl.accessapp.data.remote.ato

import com.dcl.accessapp.data.entities.UserLocal

data class UserResponse(
    val id_usuario: Int,
    val documento: String? = null,
    val nombre: String,
    val apellido: String,
    val estado: String? = null,
    val ficha_numero: Int? = null,
    val rol: String? = null,
    val asignado: Boolean? = null,
    val biometria: Boolean? = null
)

fun UserResponse.toLocal(): UserLocal {
    val necesita = if (ficha_numero != null) {
        // Es aprendiz → depende de biometria
        biometria == false
    } else {
        // No es aprendiz → nunca necesita biometría
        false
    }

    return UserLocal(
        idUsuario = id_usuario.toLong(),
        documento = documento ?: "",
        nombre = nombre,
        apellido = apellido,
        rol = rol ?: when {
            ficha_numero != null -> "aprendiz"
            asignado == true -> "instructor"
            else -> "vigilancia"
        },
        fichaNumero = ficha_numero,
        asignado = asignado,
        necesitaBiometria = necesita
    )
}

