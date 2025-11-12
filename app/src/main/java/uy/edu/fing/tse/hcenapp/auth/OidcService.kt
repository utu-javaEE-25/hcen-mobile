package uy.edu.fing.tse.hcenapp.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.browser.customtabs.CustomTabsIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID

/**
 * OidcService — gestiona el flujo OIDC Authorization Code + PKCE.
 * Abre /authorize en Custom Tabs y luego intercambia el código por tokens.
 */
class OidcService(private val context: Context) {

    private val http = OkHttpClient()

    private val prefs = context.getSharedPreferences("oidc_tmp", Context.MODE_PRIVATE)

    /** Inicia el flujo OIDC abriendo /authorize en el navegador */
    fun startAuthorization() {
        val state = UUID.randomUUID().toString()
        val nonce = randomNonce()
        val pkce = Pkce.generate()

        // Guardamos temporalmente para validación posterior
        prefs.edit().apply {
            putString("state", state)
            putString("nonce", nonce)
            putString("verifier", pkce.codeVerifier)
        }.apply()

        val uri = OidcConfig.buildAuthorizeUri(state, nonce, pkce.codeChallenge)
        val customTabs = CustomTabsIntent.Builder().build()
        customTabs.launchUrl(context, uri)
    }

    /** Intercambia el "code" recibido en el redirect por los tokens */
    suspend fun handleRedirect(uri: Uri, tokenStore: TokenStore): Boolean = withContext(Dispatchers.IO) {
        try {
            val code = uri.getQueryParameter("code")
            val state = uri.getQueryParameter("state")
            val savedState = prefs.getString("state", null)
            val verifier = prefs.getString("verifier", null)

            if (code.isNullOrBlank() || state != savedState || verifier.isNullOrBlank()) {
                Log.e("OIDC", "State o code inválidos en callback")
                return@withContext false
            }

            val body = FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("redirect_uri", OidcConfig.redirectUri)
                .add("client_id", OidcConfig.clientId)
                .add("code_verifier", verifier)
                .build()

            val req = Request.Builder()
                .url(OidcConfig.tokenEndpoint)
                .post(body)
                .header("Accept", "application/json")
                .build()

            val resp = http.newCall(req).execute()
            if (!resp.isSuccessful) {
                Log.e("OIDC", "Error en intercambio /token: ${resp.code}")
                return@withContext false
            }

            val json = JSONObject(resp.body?.string() ?: "{}")
            val access = json.optString("access_token", null)
            val id = json.optString("id_token", null)
            val refresh = json.optString("refresh_token", null)

            if (access.isNullOrBlank() || id.isNullOrBlank()) {
                Log.e("OIDC", "Tokens incompletos en respuesta /token")
                return@withContext false
            }

            tokenStore.saveTokens(access, id, refresh)
            true
        } catch (ex: Exception) {
            Log.e("OIDC", "Error manejando redirect", ex)
            false
        } finally {
            prefs.edit().clear().apply() // limpiar temporales
        }
    }

    /** Helper para crear nonce aleatorio Base64URL */
    private fun randomNonce(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    /** Permite limpiar tokens desde UI (logout manual) */
    fun logout(tokenStore: TokenStore) {
        tokenStore.clear()
        // opcional: abrir logout endpoint si el IdP lo soporta
        try {
            val uri = Uri.parse("${OidcConfig.issuer}/logout")
            val customTabs = CustomTabsIntent.Builder().build()
