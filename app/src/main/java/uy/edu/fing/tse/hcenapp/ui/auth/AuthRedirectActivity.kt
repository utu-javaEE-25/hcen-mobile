package uy.edu.fing.tse.hcenapp.ui.auth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.MainActivity
import uy.edu.fing.tse.hcenapp.auth.OidcService
import uy.edu.fing.tse.hcenapp.auth.TokenStore

/**
 * Recibe el deep link: hcenapp://oauth2redirect?code=...&state=...
 * Completa el intercambio /token y vuelve a MainActivity.
 */
@AndroidEntryPoint
class AuthRedirectActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val data: Uri? = intent?.data
        if (data == null) {
            finishToMain()
            return
        }

        val oidc = OidcService(this)
        val tokenStore = TokenStore(this)

        lifecycleScope.launch {
            val ok = oidc.handleRedirect(data, tokenStore)
            if (!ok) {
                Toast.makeText(
                    this@AuthRedirectActivity,
                    "No se pudo completar el inicio de sesión",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this@AuthRedirectActivity,
                    "Sesión iniciada",
                    Toast.LENGTH_SHORT
                ).show()
            }
            finishToMain()
        }
    }

    private fun finishToMain() {
        val i = Intent(this, MainActivity::class.java).apply {
            // Limpia la pila y reusa MainActivity
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(i)
        finish()
    }
}
