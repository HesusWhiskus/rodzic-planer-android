package com.rodzicplaner.data.repository

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptionRepository @Inject constructor(
    private val context: Context
) {
    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyGenParameterSpec(
                KeyGenParameterSpec.Builder(
                    MasterKey.DEFAULT_MASTER_KEY_ALIAS,
                    KeyProperties.KEY_ALGORITHM_AES,
                    KeyProperties.BLOCK_MODE_GCM,
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            )
            .build()
    }

    fun getEncryptedSharedPreferences(): EncryptedSharedPreferences {
        return EncryptedSharedPreferences.create(
            "encrypted_prefs",
            masterKey,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }

    fun generateDatabasePassphrase(): String {
        val prefs = getEncryptedSharedPreferences()
        val existingPassphrase = prefs.getString("database_passphrase", null)
        
        return if (existingPassphrase != null) {
            existingPassphrase
        } else {
            val newPassphrase = generateSecurePassphrase()
            prefs.edit()
                .putString("database_passphrase", newPassphrase)
                .apply()
            newPassphrase
        }
    }

    private fun generateSecurePassphrase(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
        return (1..64)
            .map { chars.random() }
            .joinToString("")
    }

    fun encryptString(plaintext: String): String {
        // Implementation would use Tink or other encryption library
        // For now, return base64 encoded (placeholder)
        return android.util.Base64.encodeToString(plaintext.toByteArray(), android.util.Base64.DEFAULT)
    }

    fun decryptString(ciphertext: String): String {
        // Implementation would use Tink or other encryption library
        // For now, return base64 decoded (placeholder)
        return String(android.util.Base64.decode(ciphertext, android.util.Base64.DEFAULT))
    }
}
