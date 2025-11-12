package uy.edu.fing.tse.hcenapp.ui.document

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import uy.edu.fing.tse.hcenapp.core.net.DocumentRepository
import java.io.File

/**
 * Renderiza un PDF página por página utilizando PdfRenderer (API 21+).
 * - No requiere permisos externos; abre el File desde cache interna.
 * - Genera bitmaps por página y los muestra en un LazyColumn.
 */
@Composable
fun PdfRendererComposable(
    file: File,
    repoProvider: (() -> DocumentRepository)? = null // por si quisieras mockear en tests
) {
    val pages = remember { mutableStateListOf<Bitmap>() }
    val error: MutableState<Throwable?> = remember { mutableStateOf(null) }

    // Abrimos el PFD y el PdfRenderer, renderizamos páginas a bitmaps, y liberamos recursos al salir.
    DisposableEffect(file.absolutePath) {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(pfd)

            // Render sincrónico y simple (una vez). Si el PDF es grande, podrías paginar bajo demanda.
            repeat(renderer.pageCount) { index ->
                val page = renderer.openPage(index)
                val bmp = Bitmap.createBitmap(
                    (page.width * 2.0).toInt(), // upscale ligero para legibilidad
                    (page.height * 2.0).toInt(),
                    Bitmap.Config.ARGB_8888
                )
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                pages.add(bmp)
            }
        } catch (t: Throwable) {
            error.value = t
        }

        onDispose {
            try {
                renderer?.close()
            } catch (_: Throwable) {}
            try {
                pfd?.close()
            } catch (_: Throwable) {}
            // Limpieza de bitmaps para evitar leaks
            pages.forEach { it.recycle() }
            pages.clear()
        }
    }

    // Muestra páginas renderizadas
    if (error.value == null) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            itemsIndexed(pages) { _, bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else {
        // Si querés, acá podés mostrar un mensaje de error en vez de dejarlo a la pantalla padre
        // (DocumentScreen ya maneja errores previos de carga/descarga).
    }
}
