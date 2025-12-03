package uy.edu.fing.tse.hcenapp.ui.document

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import uy.edu.fing.tse.hcenapp.R

/**
 * Versión simplificada del visor de documento:
 * - Muestra el docId
 * - Permite abrir un PDF remoto ficticio
 * - No usa ViewModel ni FileUtils (evita errores)
 */
@Composable
fun DocumentScreen(
    docId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = stringResource(R.string.document_view_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "ID del documento: $docId",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            enabled = !loading,
            onClick = {
                loading = true
                error = null

                // URL de ejemplo - luego se reemplaza por backend real
                val fakeUrl = "https://example.com/hcen/docs/$docId.pdf"

                try {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(Uri.parse(fakeUrl), "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(intent)
                } catch (ex: Exception) {
                    error = context.getString(R.string.document_error_fallback)
                } finally {
                    loading = false
                }
            }
        ) {
            Text(text = stringResource(R.string.document_open_with))
        }

        if (loading) {
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator()
        }

        error?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
