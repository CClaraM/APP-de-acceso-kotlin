package com.dcl.accessapp.data.secure

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore

object IdentityManager {

    private const val KEY_ALIAS = "device_identity_key"

    /**
     * Genera un par de claves EC (P-256) en el Android Keystore.
     * La clave privada NUNCA puede salir del Keystore.
     */
    fun generateKeyPair(context: Context): KeyPair {
        val keyPairGenerator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_EC,
            "AndroidKeyStore"
        )

        val parameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
        )
            .setAlgorithmParameterSpec(
                java.security.spec.ECGenParameterSpec("secp256r1") // Curva P-256
            )
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setUserAuthenticationRequired(false)
            .build()

        keyPairGenerator.initialize(parameterSpec)
        return keyPairGenerator.generateKeyPair()
    }

    /**
     * Retorna TRUE si la clave ya existe en el Keystore.
     */
    fun hasKeyPair(): Boolean {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        return keyStore.containsAlias(KEY_ALIAS)
    }

    /**
     * Obtiene la clave pública en Base64.
     * Si la clave no existe, la genera automáticamente.
     */
    fun getPublicKeyBase64(context: Context): String? {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        if (!keyStore.containsAlias(KEY_ALIAS)) {
            generateKeyPair(context)
        }

        val publicKey = keyStore.getCertificate(KEY_ALIAS)?.publicKey ?: return null
        val encoded = publicKey.encoded

        return Base64.encodeToString(encoded, Base64.NO_WRAP)
    }

    /**
     * Obtiene la clave privada (solo para operaciones internas, no se exporta).
     */
    fun getPrivateKey(): java.security.PrivateKey? {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        return keyStore.getKey(KEY_ALIAS, null) as? java.security.PrivateKey
    }
}
