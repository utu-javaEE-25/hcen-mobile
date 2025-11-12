package uy.edu.fing.tse.hcenapp.core.net

import android.content.Context
import android.os.Build
import android.util.Log

/**
 * DeviceRepository — Orquesta registro FCM y preferencias contra el backend central.
 * Usa ApiClient para inyectar Authorization: Bearer <access_token>.
 */
class DeviceRepository(private val context: Context) {

    private val api by lazy { ApiClient.create(context, DeviceApi::class.java) }

    suspend fun registerToken(fcmToken: String): Boolean {
        return try {
            val req = DeviceRegisterReq(
                token = fcmToken,
                appVersion = appVersionSafe(),
                deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
            )
            val resp = api.register(req)
            resp.ok
        } catch (e: Exception) {
            Log.e("DeviceRepository", "Error registrando token FCM", e)
            false
        }
    }

    suspend fun unregisterToken(fcmToken: String): Boolean {
        return try {
            api.unregister(fcmToken)
            true
        } catch (e: Exception) {
            Log.e("DeviceRepository", "Error desregistrando token FCM", e)
            false
        }
    }

    suspend fun getPrefs(): NotificationPrefsDTO? {
        return try {
            api.getPreferences()
        } catch (e: Exception) {
            Log.e("DeviceRepository", "Error obteniendo prefs", e)
            null
        }
    }

    suspend fun savePrefs(prefs: NotificationPrefsDTO): Boolean {
        return try {
            api.putPreferences(prefs)
            true
        } catch (e: Exception) {
            Log.e("DeviceRepository", "Error guardando prefs", e)
            false
        }
    }

    private fun appVersionSafe(): String {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            "${pInfo.versionName} (${pInfo.longVersionCode})"
        } catch (_: Exception) {
            "unknown"
        }
    }
}
