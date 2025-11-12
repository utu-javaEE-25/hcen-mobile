package uy.edu.fing.tse.hcenapp.core.net

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * AuditApi — Endpoints del historial de accesos del usuario autenticado.
 *
 * Base URL → BuildConfig.HCEN_BASE_URL (ya incluye "/api/")
 * Ejemplo completo: https://api.hcen.uy/api/audit/my-access
 */
interface AuditApi {

    /** 
     * Si el backend devuelve lista simple:
     *   GET /api/audit/my-access
     */
    @GET("audit/my-access")
    suspend fun listMyAccessSimple(): List<AuditEntryDTO>

    /**
     * Si el backend devuelve respuesta paginada:
     *   GET /api/audit/my-access?page=0&size=20
     */
    @GET("audit/my-access")
    suspend fun listMyAccessPaged(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageDTO<AuditEntryDTO>
}

/** DTO de una entrada de auditoría (ajustado al dominio HCEN). */
data class AuditEntryDTO(
    val id: Long? = null,
    val timestamp: String,          // ISO-8601 (ej: 2025-11-09T18:45:00Z)
    val action: String,             // "LOGIN", "DOC_VIEW", etc.
    val resourceId: String? = null, // ID del documento o entidad afectada
    val result: String? = null,     // "SUCCESS" / "FAILURE"
    val ip: String? = null,         // IP registrada en backend
    val actorType: String? = null   // "PACIENTE" / "PROFESIONAL" / etc.
)

/** Wrapper genérico para respuestas paginadas del backend. */
data class PageDTO<T>(
    val content: List<T> = emptyList(),
    val page: Int? = null,
    val size: Int? = null,
    val totalElements: Long? = null,
    val totalPages: Int? = null
)
