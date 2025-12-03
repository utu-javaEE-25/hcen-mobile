package uy.edu.fing.tse.hcenapp.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.MainActivity
import uy.edu.fing.tse.hcenapp.R
import uy.edu.fing.tse.hcenapp.auth.TokenStore
import uy.edu.fing.tse.hcenapp.core.net.DeviceRepository
import uy.edu.fing.tse.hcenapp.prefs.NotificationPrefs

/**
 * Servicio FCM:
 * - Registra tokens FCM en backend junto con la CI del usuario.
 * - Muestra notificaciones filtradas.
 * - Aplica deeplinks (documentos, solicitudes).
 */
class HcenFirebaseService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i("FCM", "Nuevo token FCM: $token")

        scope.launch {
            try {
                val store = TokenStore(applicationContext)
                val ci = store.getUserCi()

                if (ci.isNullOrBlank()) {
                    Log.w("FCM", "No hay CI guardada. No se registra token todavía.")
                    return@launch
                }

                val ok = DeviceRepository(applicationContext).registerToken(ci, token)
                Log.i("FCM", "Registro token backend = $ok")
            } catch (e: Exception) {
                Log.e("FCM", "Error registrando token en backend", e)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)

        val body = message.notification?.body
            ?: message.data["body"]
            ?: message.data["message"]
            ?: "Tienes una nueva notificación"

        val category = message.data["category"] ?: "SYSTEM"

        val deepLink = message.data["deeplink"]
            ?: message.data["docId"]?.let { "hcen://document/$it" }

        scope.launch {
            val prefs = NotificationPrefs.read(applicationContext)

            // FILTROS
            if (!prefs.enabled || NotificationPrefs.isQuietNow(prefs)) {
                Log.i("FCM", "Notificación omitida por horario o disabled.")
                return@launch
            }

            if (prefs.categories.isNotEmpty()
                && !prefs.categories.contains(category)
            ) {
                Log.i("FCM", "Omitida: categoría '$category' no permitida.")
                return@launch
            }

            showNotification(title, body, deepLink)
        }
    }

    private fun showNotification(title: String, body: String, deepLink: String?) {
        val channelId = "hcen_general"
        ensureChannel(channelId)

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            deepLink?.let { data = Uri.parse(it) }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )

        val notif = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(Color.parseColor("#1976D2"))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(this)
            .notify(System.currentTimeMillis().toInt(), notif)
    }

    private fun ensureChannel(channelId: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(channelId) != null) return

        val channel = NotificationChannel(
            channelId,
            "Notificaciones HCEN",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos de HCEN"
            enableLights(true)
            lightColor = Color.BLUE
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)
    }
}
