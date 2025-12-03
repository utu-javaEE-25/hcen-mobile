package uy.edu.fing.tse.hcenapp.core.net

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeviceRepository(private val context: Context) {

    private val api by lazy {
        ApiClient.create(context, DeviceApi::class.java)
    }

    suspend fun registerToken(userCi: String, fcmToken: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val req = DeviceRegisterReq(fcmToken)
                api.register(userCi, req)
                true
            } catch (e: Exception) {
                Log.e("DeviceRepository", "Error registrando token FCM", e)
                false
            }
        }

    suspend fun savePrefs(dto: NotificationPrefsDTO): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                // Cuando implementen endpoint de guardar prefs, se agrega aquí.
                Log.i("DeviceRepository", "Guardado de prefs (stub)")
            }
            true
        }
}
