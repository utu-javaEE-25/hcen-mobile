package uy.edu.fing.tse.hcenapp.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

class SimpleOidcLauncher(private val appContext: Context) {

    fun launchAuthorize(url: String) {
        try {
            val uri = Uri.parse(url)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (e: Exception) {
            Log.e("SimpleOIDC", "Error abriendo navegador", e)
        }
    }
}
