package uy.edu.fing.tse.hcenapp.core.net

import android.content.Context
import android.os.ParcelFileDescriptor
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.buffer
import okio.sink
import java.io.File
import java.io.IOException

/**
 * Repository de Documentos:
 * - Obtiene metadatos
 * - Descarga el PDF a cache interna (segura)
 * - Expone utilidades para abrir con PdfRenderer (PFD)
 */
class DocumentRepository(private val context: Context) {

    private val api by lazy { ApiClient.create(context, DocumentApi::class.java) }

    /**
     * Trae metadatos de un documento HCE.
     * Devuelve null si hay error (loggea el detalle).
     */
    suspend fun fetchMeta(docId: String): DocumentMetaDTO? = withContext(Dispatchers.IO) {
        runCatching { api.getDocumentMeta(docId) }
            .onFailure { Log.e("DocumentRepository", "Error obteniendo metadatos ($docId)", it) }
            .getOrNull()
    }

    /**
     * Descarga el PDF de un documento a cache interna.
     * Retorna el File si fue exitoso, o null en caso de error.
     */
    suspend fun downloadPdfToCache(docId: String, fileNameHint: String? = null): File? =
        withContext(Dispatchers.IO) {
            try {
                // 1) Descargar stream
                val body = api.downloadDocumentContent(docId)

                // 2) Determinar nombre (por hint o por metadatos remotos si no hay hint)
                val name = fileNameHint ?: fetchMeta(docId)?.resolvedFileName() ?: "document_$docId.pdf"

                // 3) Guardar en /cache/hcen_docs/{nombre}
                val dir = File(context.cacheDir, "hcen_docs").apply { mkdirs() }
                val outFile = File(dir, sanitizeFileName(name))

                body.use { rb ->
                    rb.source().use { source ->
                        outFile.sink().buffer().use { sink ->
                            sink.writeAll(source)
                            sink.flush()
                        }
                    }
                }
                outFile
            } catch (e: Exception) {
                Log.e("DocumentRepository", "Error descargando PDF ($docId)", e)
                null
            }
        }

    /**
     * Abre un File como ParcelFileDescriptor (para PdfRenderer).
     * El caller es responsable de cerrar el PFD.
     */
    fun openPfdFor(file: File): ParcelFileDescriptor? {
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        } catch (e: IOException) {
            Log.e("DocumentRepository", "No se pudo abrir PFD para ${file.absolutePath}", e)
            null
        }
    }

    /**
     * Por si querés limpiar cache de documentos (ej: al cerrar sesión).
     */
    fun clearCache(): Boolean {
        val dir = File(context.cacheDir, "hcen_docs")
        if (!dir.exists()) return true
        return dir.deleteRecursively()
    }

    // ----------------------
    // Helpers
    // ----------------------

    private fun sanitizeFileName(name: String): String {
        // Remueve caracteres problemáticos en nombres de archivo
        return name.replace(Regex("""[\\/:*?"<>|]"""), "_").trim().ifBlank { "document.pdf" }
    }
}
