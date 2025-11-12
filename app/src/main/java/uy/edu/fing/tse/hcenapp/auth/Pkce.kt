package uy.edu.fing.tse.hcenapp.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Utilidades PKCE (RFC 7636) para Authorization Code + S256.
 * - code_verifier: random URL-safe [43..128] chars
 * - code_challenge: BASE64URL-ENCODE(SHA256(code_verifier)) sin padding
 */
object Pkce {

    private const val VERIFIER_MIN_LEN = 43
    private const val VERIFIER_MAX_LEN = 128
    private val RANDOM = SecureRandom()

    // Conjunto recomendado de caracteres para el code_verifier (URL-safe)
    private const val URL_SAFE_CHARS =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-._~"

    data class Pair(val codeVerifier: String, val codeChallenge: String)

    /** Genera un par (verifier, challenge) con longitud por defecto 64. */
    fun generate(length: Int = 64): Pair {
        require(length in VERIFIER_MIN_LEN..VERIFIER_MAX_LEN) {
            "PKCE code_verifier length must be in [$VERIFIER_MIN_LEN..$VERIFIER_MAX_LEN]"
        }
        val verifier = randomUrlSafeString(length)
        val challenge = sha256B64UrlNoPadding(verifier)
        return Pair(verifier, challenge)
    }

    /** Crea un string URL-safe aleatorio de la longitud solicitada. */
    private fun randomUrlSafeString(length: Int): String {
        val sb = StringBuilder(length)
        repeat(length) {
            val idx = RANDOM.nextInt(URL_SAFE_CHARS.length)
            sb.append(URL_SAFE_CHARS[idx])
        }
        return sb.toString()
    }

    /** code_challenge = BASE64URL-ENCODE(SHA-256(verifier)) sin padding '=' */
    private fun sha256B64UrlNoPadding(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(input.toByteArray(Charsets.US_ASCII))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }
}
