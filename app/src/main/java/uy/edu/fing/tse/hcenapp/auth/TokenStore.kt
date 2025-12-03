package uy.edu.fing.tse.hcenapp.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

/**
 * TokenStore — guarda tokens y metadatos de sesión de forma segura.
 */
class TokenStore(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        "hcen_tokens",
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveTokens(
        accessToken: String?,
        idToken: String?,
        refreshToken: String?,
        expiresAt: Long? = null,
        userCi: String? = null
    ) {
        prefs.edit().apply {
            putString("access_token", accessToken)
            putString("id_token", idToken)
            putString("refresh_token", refreshToken)
            expiresAt?.let { putLong("expires_at", it) }
            userCi?.let { putString("user_ci", it) }
        }.apply()
    }

    fun getAccessToken(): String? = prefs.getString("access_token", null)
    fun getIdToken(): String? = prefs.getString("id_token", null)
    fun getRefreshToken(): String? = prefs.getString("refresh_token", null)
    fun getUserCi(): String? = prefs.getString("user_ci", null)

    fun clear() {
        prefs.edit().clear().apply()
    }

    /**
     * Chequea si existe token válido.
     * Soporta expiración si la sabemos.
     */
    fun hasValidSession(): Boolean {
        val token = getAccessToken()
        if (token.isNullOrBlank()) return false

        val exp = prefs.getLong("expires_at", -1)
        if (exp > 0 && System.currentTimeMillis() > exp) return false

        return true
    }
}
