package uy.edu.fing.tse.hcenapp.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

/**
 * Utilidades de archivos locales (lectura/escritura temporal, URIs seguras, etc.)
 * Usado para descargar, abrir o compartir PDFs desde HCEN Mobile.
 */
object FileUtils {

    /**
     * Guarda un [InputStream] en un archivo temporal dentro del almacenamiento interno.
     * Devuelve el [File] resultante o `null` si falla.
     *
     * @param context Contexto Android (no debe ser nulo)
     * @param inputStream flujo de entrada (por ejemplo, respuesta del backend)
     * @param name nombre sugerido del archivo (ej. "documento.pdf")
     */
    fun saveTempFile(context: Context, inputStream: InputStream, name: String): File? {
        return try {
            val dir = File(context.cacheDir, "docs")
            if (!dir.exists()) dir.mkdirs()

            val file = File(dir, sanitizeFileName(name))
            FileOutputStream(file).use { out ->
                copyStream(inputStream, out)
            }
            file
        } catch (e: Exception) {
            Log.e("FileUtils", "Error guardando archivo temporal", e)
            null
        }
    }

    /**
     * Devuelve un [Uri] seguro (FileProvider) para compartir o abrir el archivo con otras apps.
     *
     * Importante:
     *  - Declarar provider en el AndroidManifest.
     *  - Agregar en `res/xml/file_paths.xml` el path correspondiente.
     */
    fun getUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
    }

    /**
     * Crea (si no existe) una carpeta de descargas pública en /Documents/HCEN
     * y devuelve el archivo destino.
     */
    fun getExternalFile(context: Context, name: String): File? {
        return try {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                "HCEN"
            )
            if (!dir.exists()) dir.mkdirs()
            File(dir, sanitizeFileName(name))
        } catch (e: Exception) {
            Log.e("FileUtils", "Error creando archivo externo", e)
            null
        }
    }

    /** Copia segura de stream */
    private fun copyStream(input: InputStream, output: OutputStream) {
        val buffer = ByteArray(8192)
        var bytes: Int
        while (input.read(buffer).also { bytes = it } != -1) {
            output.write(buffer, 0, bytes)
        }
    }

    /** Limpia caracteres inválidos en nombres de archivo */
    private fun sanitizeFileName(name: String): String {
        return name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
    }
}
