package uy.edu.fing.tse.hcenapp.core.net

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming

/**
 * API de Documentos — alineada con el backend (javaEE_9nov.txt):
 *  - GET /api/documents/{id}           → metadatos del documento
 *  - GET /api/documents/{id}/content   → contenido binario (PDF)
 *
 * Nota: El prefijo /api/ lo maneja el ApiClient con la baseUrl (HCEN_BASE_URL).
 */
interface DocumentApi {

    @GET("documents/{id}")
    suspend fun getDocumentMeta(@Path("id") id: String): DocumentMetaDTO

    @Streaming
    @GET("documents/{id}/content")
    suspend fun downloadDocumentContent(@Path("id") id: String): ResponseBody
}

/**
 * DTO flexible para metadatos.
 * Mantenemos campos opcionales para tolerar cambios del backend sin romper el cliente.
 */
data class DocumentMetaDTO(
    val id: String,
    val name: String? = null,
    val displayName: String? = null,
    val mimeType: String? = "application/pdf",
    val sizeBytes: Long? = null,
    val createdAt: String? = null,     // ISO-8601
    val updatedAt: String? = null,     // ISO-8601
    val patientId: String? = null,
    val pages: Int? = null,
    val sourceSystem: String? = null
) {
    fun resolvedFileName(): String =
        (displayName ?: name ?: "document_$id").let {
            if (it.endsWith(".pdf", ignoreCase = true)) it else "$it.pdf"
        }
}
