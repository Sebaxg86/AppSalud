package com.sebaxg86.appsalud.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal object PasswordHasher {
    fun newSalt(): String {
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hash(password: String, salt: String): String =
        Base64.encodeToString(derive(password, salt), Base64.NO_WRAP)

    fun matches(password: String, salt: String, expectedHash: String): Boolean =
        MessageDigest.isEqual(derive(password, salt), Base64.decode(expectedHash, Base64.NO_WRAP))

    private fun derive(password: String, salt: String): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), Base64.decode(salt, Base64.NO_WRAP), 600_000, 256)

        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
