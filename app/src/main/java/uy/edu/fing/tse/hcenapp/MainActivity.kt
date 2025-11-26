package uy.edu.fing.tse.hcenapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import uy.edu.fing.tse.hcenapp.ui.navigation.AppNavHost
import uy.edu.fing.tse.hcenapp.ui.theme.HcenappTheme

import androidx.activity.viewModels
import uy.edu.fing.tse.hcenapp.ui.login.LoginViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val loginViewModel: LoginViewModel by viewModels()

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
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "No se pudo obtener token", task.exception)
                    return@addOnCompleteListener
                }
                Log.i("FCM", "Token actual: ${task.result}")
            }

        // Contenido Compose
        setContent {
            HcenappTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    AppNavHost(navController, loginViewModel)
                }
            }
        }
        // Handle deep link
        handleIntent(intent)
    }

    override fun onNewIntent(intent: android.content.Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: android.content.Intent?) {
        if (intent?.action == android.content.Intent.ACTION_VIEW) {
            val data = intent.data
            if (data != null && ((data.scheme == "hcenapp" && data.host == "callback") || (data.scheme == "http" && data.host == "localhost"))) {
                val code = data.getQueryParameter("code")
                if (code != null) {
                    Log.d("Auth", "Authorization code received: $code")
                    loginViewModel.handleAuthCode(code)
                }
            }
        }
    }
}
