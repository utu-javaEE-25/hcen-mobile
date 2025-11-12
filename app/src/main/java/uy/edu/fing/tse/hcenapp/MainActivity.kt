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
import dagger.hilt.android.AndroidEntryPoint
import uy.edu.fing.tse.hcenapp.auth.TokenStore
import uy.edu.fing.tse.hcenapp.ui.navigation.AppNavHost
import uy.edu.fing.tse.hcenapp.ui.navigation.Routes
import uy.edu.fing.tse.hcenapp.ui.theme.HcenappTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var navControllerRef: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Android 13+ → solicitar permiso de notificaciones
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

        // Obtener e imprimir el token FCM actual
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "No se pudo obtener token FCM", task.exception)
                return@addOnCompleteListener
            }
            Log.i("FCM", "Token FCM actual: ${task.result}")
        }

        // UI Compose
        setContent {
            HcenappTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    navControllerRef = navController

                    // Verificamos si el usuario ya tiene sesión iniciada
                    val hasSession = TokenStore(this).hasValidSession()

                    // Si no hay sesión, se navega a login; si hay, al home
                    AppNavHost(
                        navController = navController,
                        startDestination = if (hasSession) Routes.HOME else Routes.LOGIN
                    )

                    // Intent inicial (por si viene de deeplink)
                    LaunchedEffect(Unit) {
                        val handled = navController.handleDeepLink(intent)
                        Log.d(
                            "DEEPLINK",
                            "handleDeepLink(coldStart) handled=$handled data=${intent?.data}"
                        )
                    }
                }
            }
        }
    }

    // App ya abierta: volver a resolver el deeplink recibido
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent != null && ::navControllerRef.isInitialized) {
            setIntent(intent)
            val handled = navControllerRef.handleDeepLink(intent)
            Log.d(
                "DEEPLINK",
                "handleDeepLink(onNewIntent) handled=$handled data=${intent.data}"
            )
        }
    }
}
