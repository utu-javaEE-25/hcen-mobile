package uy.edu.fing.tse.hcenapp.auth

import android.util.Base64
import org.json.JSONObject

/**
 * Utilidad para parsear JWT sin dependencias externas.
 */
object JwtUtils {

    /**
     * Decodifica la parte de payload del JWT y devuelve los claims como JSONObject.
     */
    fun parse(idToken: String): JSONObject {
        return try {
            val parts = idToken.split(".")
            if (parts.size != 3) return JSONObject()

            val payload = parts[1]
            val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            val json = String(decoded, Charsets.UTF_8)
            JSONObject(json)
        } catch (e: Exception) {
            JSONObject()
        }
    }
}
