package uy.edu.fing.tse.hcenapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging
import uy.edu.fing.tse.hcenapp.ui.navigation.AppNavHost
import uy.edu.fing.tse.hcenapp.ui.theme.HcenappTheme

class MainActivity : ComponentActivity() {

    private lateinit var navControllerRef: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Android 13+ → pedir permiso de notificaciones
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1000
                )
            }
        }

        // Obtener e imprimir el token FCM
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "No se pudo obtener token", task.exception)
                return@addOnCompleteListener
            }
            Log.i("FCM", "Token actual: ${task.result}")
        }

        // UI Compose
        setContent {
            HcenappTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    navControllerRef = navController
                    AppNavHost(navController)

                    // Cold start: intentar resolver el deeplink del intent inicial
                    LaunchedEffect(Unit) {
                        val handled = navController.handleDeepLink(intent)
                        Log.d("DEEPLINK", "handleDeepLink(coldStart) handled=$handled data=${intent?.data}")
                    }
                }
            }
        }
    }

    // App ya abierta: volver a resolver el deeplink
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent != null && ::navControllerRef.isInitialized) {
            setIntent(intent)
            val handled = navControllerRef.handleDeepLink(intent)
            Log.d("DEEPLINK", "handleDeepLink(onNewIntent) handled=$handled data=${intent.data}")
        }
    }
}
