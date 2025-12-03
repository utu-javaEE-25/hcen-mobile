package uy.edu.fing.tse.hcenapp.push

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.*
import kotlinx.coroutines.suspendCancellableCoroutine
import uy.edu.fing.tse.hcenapp.auth.TokenStore
import uy.edu.fing.tse.hcenapp.core.net.DeviceRepository
import uy.edu.fing.tse.hcenapp.core.net.NotificationPrefsDTO
import uy.edu.fing.tse.hcenapp.prefs.NotificationPrefs
import kotlin.coroutines.resume

/**
 * BootReceiver:
 * - Re-registra token FCM post BOOT_COMPLETED.
 * - Sincroniza preferencias locales con el backend.
 *
 * Requiere permiso RECEIVE_BOOT_COMPLETED y android:exported="false" en manifest.
 */
class BootReceiver : BroadcastReceiver() {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        val pending = goAsync()
        val appContext = context.applicationContext

        ioScope.launch {
            try {
                val store = TokenStore(appContext)
                val ci = store.getUserCi()

                // 1) Re-registrar token FCM solo si hay sesión
                if (ci.isNullOrBlank()) {
                    Log.w("BootReceiver", "CI no disponible. Se omite registro FCM.")
                } else {
                    val token = getFcmToken()
                    if (!token.isNullOrBlank()) {
                        val ok = DeviceRepository(appContext).registerToken(ci, token)
                        Log.i("BootReceiver", "Re-registro token backend = $ok")
                    } else {
                        Log.w("BootReceiver", "No se obtuvo token FCM en boot.")
                    }
                }

                // 2) Re-sincronizar preferencias locales → backend
                runCatching {
                    val local = NotificationPrefs.read(appContext)

                    DeviceRepository(appContext).savePrefs(
                        NotificationPrefsDTO(
                            enabled = local.enabled,
                            categories = local.categories.toList(),   // IMPORTANTÍSIMO
                            quietStart = local.quietStart,
                            quietEnd = local.quietEnd
                        )
                    )

                    Log.i("BootReceiver", "Preferencias de notificaciones sincronizadas.")
                }.onFailure {
                    Log.w("BootReceiver", "Error sincronizando prefs: ${it.message}")
                }

            } catch (e: Exception) {
                Log.e("BootReceiver", "Error en rutina post-boot", e)
            } finally {
                pending.finish()
            }
        }
    }

    /**
     * Obtiene token FCM actual de manera suspendida.
     */
    private suspend fun getFcmToken(): String? = suspendCancellableCoroutine { cont ->
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!cont.isActive) return@addOnCompleteListener
            cont.resume(task.result)
        }
    }
}
