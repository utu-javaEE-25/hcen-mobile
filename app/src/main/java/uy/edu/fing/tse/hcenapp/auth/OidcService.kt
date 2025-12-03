package uy.edu.fing.tse.hcenapp.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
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
 * OidcService — Authorization Code + PKCE para mobile.
 *
 * - Usa appContext para prefs/red.
 * - Para abrir el navegador usamos ACTION_VIEW + FLAG_ACTIVITY_NEW_TASK.
 */
class OidcService(private val appContext: Context) {

    private val http = OkHttpClient()
    private val prefs = appContext.getSharedPreferences("oidc_tmp", Context.MODE_PRIVATE)

    /** Inicia flujo OIDC abriendo /authorize en el navegador */
    fun startAuthorization() {
        val state = UUID.randomUUID().toString()
        val nonce = randomNonce()
        val pkce = Pkce.generate()

        prefs.edit().apply {
            putString("state", state)
            putString("nonce", nonce)
            putString("verifier", pkce.codeVerifier)
        }.apply()

        val uri = OidcConfig.buildAuthorizeUri(state, nonce, pkce.codeChallenge)

        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (e: Exception) {
            Log.e("OIDC", "Error iniciando autorización OIDC", e)
        }
    }

    /** Intercambio /token */
    suspend fun handleRedirect(uri: Uri, tokenStore: TokenStore): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val code = uri.getQueryParameter("code")
                val state = uri.getQueryParameter("state")
                val savedState = prefs.getString("state", null)
                val verifier = prefs.getString("verifier", null)

                if (code.isNullOrBlank() ||
                    state != savedState ||
                    verifier.isNullOrBlank()
                ) {
                    Log.e("OIDC", "Callback inválido: state/code/verifier incorrectos")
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
                val raw = resp.body?.string() ?: ""

                if (!resp.isSuccessful) {
                    Log.e("OIDC", "HTTP ${resp.code} en intercambio /token: $raw")
                    return@withContext false
                }

                val json = JSONObject(raw)
                val access = json.optString("access_token", null)
                val idToken = json.optString("id_token", null)
                val refresh = json.optString("refresh_token", null)

                if (access.isNullOrBlank() || idToken.isNullOrBlank()) {
                    Log.e("OIDC", "Tokens incompletos: $json")
                    return@withContext false
                }

                tokenStore.saveTokens(access, idToken, refresh)
                true

            } catch (ex: Exception) {
                Log.e("OIDC", "Error procesando redirect", ex)
                false
            } finally {
                prefs.edit().clear().apply()
            }
        }

    /** Nonce aleatorio */
    private fun randomNonce(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    /** Logout básico: abre endpoint de logout en el navegador */
    fun logout(tokenStore: TokenStore) {
        tokenStore.clear()
        try {
            val uri = Uri.parse("${OidcConfig.issuer}/logout")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (ex: Exception) {
            Log.e("OIDC", "Error en logout opcional", ex)
        }
    }
}
