package com.example.data.local

import android.content.Context
import android.util.Base64
import androidx.core.content.edit
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AdminAuthManager(context: Context) {

  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun isAdminConfigured(): Boolean {
    return !prefs.getString(KEY_USERNAME, null).isNullOrBlank() &&
      !prefs.getString(KEY_PASSWORD_HASH, null).isNullOrBlank() &&
      !prefs.getString(KEY_SALT, null).isNullOrBlank()
  }

  fun getConfiguredUsername(): String? = prefs.getString(KEY_USERNAME, null)

  fun setupAdmin(username: String, password: String): Result<Unit> {
    if (isAdminConfigured()) {
      return Result.failure(IllegalStateException("Conta de administrador já configurada."))
    }
    val cleanUser = username.trim()
    val cleanPass = password.trim()
    if (cleanUser.length < 3) {
      return Result.failure(IllegalArgumentException("O usuário deve ter pelo menos 3 caracteres."))
    }
    if (cleanPass.length < 4) {
      return Result.failure(IllegalArgumentException("A senha deve ter pelo menos 4 caracteres."))
    }

    saveCredentials(cleanUser, cleanPass)
    return Result.success(Unit)
  }

  fun verifyAdmin(username: String, password: String): Boolean {
    val storedUser = prefs.getString(KEY_USERNAME, null) ?: return false
    val storedHash = prefs.getString(KEY_PASSWORD_HASH, null) ?: return false
    val storedSaltB64 = prefs.getString(KEY_SALT, null) ?: return false

    if (!storedUser.equals(username.trim(), ignoreCase = true)) {
      return false
    }

    return verifyPasswordHash(password.trim(), storedSaltB64, storedHash)
  }

  fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
    val storedUser = prefs.getString(KEY_USERNAME, null)
      ?: return Result.failure(IllegalStateException("Administrador não configurado."))
    val storedHash = prefs.getString(KEY_PASSWORD_HASH, null)
      ?: return Result.failure(IllegalStateException("Administrador não configurado."))
    val storedSaltB64 = prefs.getString(KEY_SALT, null)
      ?: return Result.failure(IllegalStateException("Administrador não configurado."))

    if (!verifyPasswordHash(currentPassword.trim(), storedSaltB64, storedHash)) {
      return Result.failure(IllegalArgumentException("Senha atual incorreta."))
    }
    if (newPassword.trim().length < 4) {
      return Result.failure(IllegalArgumentException("A nova senha deve ter pelo menos 4 caracteres."))
    }

    saveCredentials(storedUser, newPassword.trim())
    return Result.success(Unit)
  }

  private fun saveCredentials(username: String, password: String) {
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
    val hashB64 = hashPassword(password, salt)

    prefs.edit {
      putString(KEY_USERNAME, username)
      putString(KEY_SALT, saltB64)
      putString(KEY_PASSWORD_HASH, hashB64)
    }
  }

  private fun verifyPasswordHash(password: String, saltB64: String, expectedHashB64: String): Boolean {
    return try {
      val salt = Base64.decode(saltB64, Base64.NO_WRAP)
      val actualHash = Base64.decode(hashPassword(password, salt), Base64.NO_WRAP)
      val expectedHash = Base64.decode(expectedHashB64, Base64.NO_WRAP)
      MessageDigest.isEqual(actualHash, expectedHash)
    } catch (_: Exception) {
      false
    }
  }

  private fun hashPassword(password: String, salt: ByteArray): String {
    val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
    val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
    val hash = factory.generateSecret(spec).encoded
    spec.clearPassword()
    return Base64.encodeToString(hash, Base64.NO_WRAP)
  }

  companion object {
    private const val PREFS_NAME = "cotada_admin_prefs"
    private const val KEY_USERNAME = "admin_username"
    private const val KEY_SALT = "admin_salt"
    private const val KEY_PASSWORD_HASH = "admin_password_hash"
    private const val SALT_BYTES = 16
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH_BITS = 256
  }
}
