package uy.edu.fing.tse.hcenapp.ui.document

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import uy.edu.fing.tse.hcenapp.R
import uy.edu.fing.tse.hcenapp.util.FileUtils
import java.io.File

/**
 * Visor de Documento de HCE:
 * - Carga metadatos y PDF (vía ViewModel)
 * - Muestra progreso, errores y el contenido PDF
 * - Agrega botón "Abrir con..." usando FileProvider
 */
@Composable
fun DocumentScreen(
    docId: String,
    vm: DocumentViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    // Dispara carga cuando cambia el docId
    LaunchedEffect(docId) { vm.load(docId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        // Header con título del documento
        Text(
            text = state.meta?.displayName ?: state.meta?.name ?: stringResource(R.string.document_view_title),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(8.dp))

        // Subtítulo con info básica (opcional)
        state.meta?.let { meta ->
            val mime = meta.mimeType ?: "application/pdf"
            Text(
                text = "${mime} • ${meta.sizeBytes?.let { "${it} bytes" } ?: ""}".trim(),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(12.dp))

        when {
            state.error != null -> ErrorSection(
                message = state.error ?: stringResource(id = R.string.document_error_fallback),
                onRetry = { vm.retry(docId) }
            )

            state.loadingMeta || state.loadingPdf -> LoadingSection()

            state.file != null -> PdfSection(file = state.file)
        }
    }
}

@Composable
private fun LoadingSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Text(text = stringResource(id = R.string.document_loading))
        }
    }
}

@Composable
private fun ErrorSection(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry) {
            Text(text = stringResource(id = R.string.document_retry))
        }
    }
}

@Composable
private fun PdfSection(file: File) {
    val context = LocalContext.current

    // Placeholder (si después integrás un renderer nativo)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(id = R.string.document_opening),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Botón "Abrir con..." usando FileProvider
            Button(
                onClick = {
                    val uri: Uri = FileUtils.getUriForFile(context, file)
                    val openIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    // Mostrar chooser para que el usuario elija visor de PDF
                    context.startActivity(
                        Intent.createChooser(openIntent, "Abrir documento")
                    )
                }
            ) {
                Text("Abrir con…")
            }
        }
    }
}
