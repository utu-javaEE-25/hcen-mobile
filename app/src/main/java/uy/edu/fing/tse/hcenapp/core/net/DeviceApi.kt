package uy.edu.fing.tse.hcenapp.core.net

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * DeviceApi — Registro de dispositivo y preferencias de notificaciones del usuario móvil.
 * Rutas parametrizadas para mapear con tu backend central.
 *
 * NOTA: Ajustá PATH_* si tu API usa otras rutas.
 */
interface DeviceApi {

    companion object {
        const val PATH_REGISTER = "devices/register"
        const val PATH_UNREGISTER = "devices/{token}"
        const val PATH_GET_PREFS = "devices/me/preferences"
        const val PATH_PUT_PREFS = "devices/me/preferences"
    }

    @POST(PATH_REGISTER)
    suspend fun register(@Body req: DeviceRegisterReq): DeviceRegisterResp

    @DELETE(PATH_UNREGISTER)
    suspend fun unregister(@Path("token") token: String)

    @GET(PATH_GET_PREFS)
    suspend fun getPreferences(): NotificationPrefsDTO

    @PUT(PATH_PUT_PREFS)
    suspend fun putPreferences(@Body prefs: NotificationPrefsDTO): NotificationPrefsDTO
}

/** Payloads */

data class DeviceRegisterReq(
    val token: String,
    val platform: String = "ANDROID",
    val appVersion: String? = null,
    val deviceModel: String? = null
)

data class DeviceRegisterResp(
    val ok: Boolean = true
)

data class NotificationPrefsDTO(
    val enabled: Boolean = true,
    val categories: List<String> = listOf("DOC"), // ejemplo: DOC, SECURITY, SYSTEM
    val quietStart: String? = null,               // "22:00"
    val quietEnd: String? = null                  // "07:00"
)
