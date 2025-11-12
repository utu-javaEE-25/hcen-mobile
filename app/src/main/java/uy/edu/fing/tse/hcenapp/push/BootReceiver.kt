package uy.edu.fing.tse.hcenapp.push

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import uy.edu.fing.tse.hcenapp.core.net.DeviceRepository
import uy.edu.fing.tse.hcenapp.core.net.NotificationPrefsDTO
import uy.edu.fing.tse.hcenapp.prefs.NotificationPrefs
import kotlin.coroutines.resume

/**
 * BootReceiver
 * Se ejecuta tras reiniciar el dispositivo (BOOT_COMPLETED).
 * - Revalida/actualiza el token FCM en el backend.
 * - Opcional: re-sincroniza preferencias de notificaciones (local -> backend).
 *
 * Importante:
 *  - Declarado en AndroidManifest con android:exported="false"
 *  - Requiere permiso RECEIVE_BOOT_COMPLETED en el manifest
 */
class BootReceiver : BroadcastReceiver() {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        // Permite trabajo asíncrono sin bloquear onReceive
        val pending = goAsync()
        val appContext = context.applicationContext

        ioScope.launch {
            try {
                // 1) Obtener el token FCM actual
                val token = getFcmToken()
                if (!token.isNullOrBlank()) {
                    val ok = DeviceRepository(appContext).registerToken(token)
                    Log.i("BootReceiver", "Re-registro de token FCM en backend = $ok")
                } else {
                    Log.w("BootReceiver", "No se obtuvo token FCM en BOOT_COMPLETED")
                }

                // 2) (Opcional) Re-sincronizar preferencias locales -> backend
                runCatching {
                    val local = NotificationPrefs.read(appContext)
                    DeviceRepository(appContext).savePrefs(
                        NotificationPrefsDTO(
                            enabled = local.enabled,
                            categories = local.categories,
                            quietStart = local.quietStart,
                            quietEnd = local.quietEnd
                        )
                    )
                    Log.i("BootReceiver", "Preferencias de notificaciones sincronizadas")
                }.onFailure {
                    Log.w("BootReceiver", "No se pudieron sincronizar preferencias: ${it.message}")
                }
            } catch (e: Exception) {
                Log.e("BootReceiver", "Error en rutina post-boot", e)
            } finally {
                pending.finish()
            }
        }
    }

    /**
     * Suspende hasta obtener el token FCM actual (o null si falla).
     */
    private suspend fun getFcmToken(): String? = suspendCancellableCoroutine { cont ->
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (!cont.isActive) return@addOnCompleteListener
                if (task.isSuccessful) {
                    cont.resume(task.result)
                } else {
                    Log.w("BootReceiver", "Fallo al obtener token FCM", task.exception)
                    cont.resume(null)
                }
            }
        } catch (e: Exception) {
            Log.e("BootReceiver", "Excepción obteniendo token FCM", e)
            if (cont.isActive) cont.resume(null)
        }
    }
}
