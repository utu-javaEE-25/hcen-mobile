package uy.edu.fing.tse.hcenapp.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

/**
 * TokenStore — guarda y recupera los tokens de sesión de forma segura.
 * Usa EncryptedSharedPreferences (AES256-GCM + AES256-KW).
 */
class TokenStore(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        "hcen_tokens",
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveTokens(accessToken: String?, idToken: String?, refreshToken: String?) {
        prefs.edit().apply {
            putString("access_token", accessToken)
            putString("id_token", idToken)
            putString("refresh_token", refreshToken)
        }.apply()
    }

    fun getAccessToken(): String? = prefs.getString("access_token", null)
    fun getIdToken(): String? = prefs.getString("id_token", null)
    fun getRefreshToken(): String? = prefs.getString("refresh_token", null)

    fun clear() {
        prefs.edit().clear().apply()
    }

    fun hasValidSession(): Boolean {
        val token = getAccessToken()
        return !token.isNullOrBlank()
    }
}
