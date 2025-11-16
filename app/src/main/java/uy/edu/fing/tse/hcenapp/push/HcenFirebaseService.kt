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
import uy.edu.fing.tse.hcenapp.core.net.DeviceRepository
import uy.edu.fing.tse.hcenapp.prefs.NotificationPrefs

/**
 * Servicio FCM para HCEN:
 * - Registra tokens nuevos en el backend.
 * - Muestra notificaciones locales filtradas por categoría y horario.
 * - Soporta deeplinks (por ejemplo, hcen://document/{docId}).
 */
class HcenFirebaseService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i("FCM", "onNewToken() llamado. Nuevo token FCM: $token")
    
        serviceScope.launch {
            try {
                Log.i("FCM", "Llamando DeviceRepository.registerToken(...)")
                val ok = DeviceRepository(applicationContext).registerToken(token)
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

        // Deep link genérico (puede apuntar a solicitud o documento)
        val deepLink = message.data["deeplink"]
            ?: message.data["docId"]?.let { "hcen://document/$it" }

        serviceScope.launch {
            val prefs = NotificationPrefs.read(applicationContext)

            // Filtro por preferencias
            if (!prefs.enabled || NotificationPrefs.isQuietNow(prefs)) {
                Log.i("FCM", "Notificación omitida (enabled=${prefs.enabled}, quietHours)")
                return@launch
            }
            if (prefs.categories.isNotEmpty() && !prefs.categories.contains(category)) {
                Log.i("FCM", "Notificación omitida (category=$category no habilitada)")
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

        val pending = PendingIntent.getActivity(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(Color.parseColor("#1976D2"))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        with(NotificationManagerCompat.from(this)) {
            notify(System.currentTimeMillis().toInt(), notification)
        }
    }

    private fun ensureChannel(channelId: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = nm.getNotificationChannel(channelId)
        if (existing != null) return

        val channel = NotificationChannel(
            channelId,
            "Notificaciones HCEN",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos y eventos de HCEN"
            enableLights(true)
            lightColor = Color.BLUE
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)
    }
}
