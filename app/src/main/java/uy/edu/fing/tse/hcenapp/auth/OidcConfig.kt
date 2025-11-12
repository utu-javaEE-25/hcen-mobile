package uy.edu.fing.tse.hcenapp.auth

import android.net.Uri
import uy.edu.fing.tse.hcenapp.BuildConfig

/**
 * Configuración OIDC tomada de BuildConfig (definida en build.gradle).
 * Centraliza endpoints, clientId, scopes y redirectUri.
 */
object OidcConfig {

    val issuer: String by lazy { BuildConfig.OIDC_ISSUER }
    val authorizationEndpoint: String by lazy { BuildConfig.OIDC_AUTH }
    val tokenEndpoint: String by lazy { BuildConfig.OIDC_TOKEN }
    val jwksEndpoint: String by lazy { BuildConfig.OIDC_JWKS }

    val clientId: String by lazy { BuildConfig.OIDC_CLIENT_ID }
    val redirectUri: String by lazy { BuildConfig.OIDC_REDIRECT_URI }

    /** Scopes separados por espacio en build.gradle */
    val scopes: List<String> by lazy {
        BuildConfig.OIDC_SCOPES.split(' ').filter { it.isNotBlank() }
    }

    /**
     * Construye la URL de /authorize para Authorization Code + PKCE.
     * - state y nonce deben persistirse temporalmente para validar en el callback.
     * - codeChallenge generado por PKCE (S256).
     */
    fun buildAuthorizeUri(
        state: String,
        nonce: String,
        codeChallenge: String
    ): Uri {
        return Uri.parse(authorizationEndpoint).buildUpon()
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("scope", scopes.joinToString(" "))
            .appendQueryParameter("state", state)
            .appendQueryParameter("nonce", nonce)
            .appendQueryParameter("code_challenge", codeChallenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .build()
    }
}
