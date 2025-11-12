package uy.edu.fing.tse.hcenapp.core.net

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API de Políticas de Acceso a HCE.
 *
 * Convención alineada a lo que ya usamos:
 *  - /api/audit/my-access
 *  - /api/devices/preferences
 *
 * Por eso acá usamos:
 *  - GET  /policies/my                 → obtener política del usuario autenticado
 *  - PUT  /policies/my                 → actualizar política del usuario
 *  - GET  /policies/actors             → búsqueda de actores (médicos/centros) para whitelist
 *  - POST /policies/whitelist          → agregar actor a whitelist
 *  - DELETE /policies/whitelist/{id}   → remover actor de whitelist
 *
 * Si el backend tuviera nombres distintos (p. ej. /access-policy),
 * basta con ajustar los @GET/@PUT sin tocar el resto de la app.
 */
interface PolicyApi {

    @GET("policies/my")
    suspend fun getMyPolicy(): PolicyDTO

    @PUT("policies/my")
    suspend fun updateMyPolicy(@Body policy: PolicyDTO): PolicyDTO

    // Búsqueda de actores habilitables (para whitelist)
    @GET("policies/actors")
    suspend fun searchActors(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): List<ActorDTO>

    @POST("policies/whitelist")
    suspend fun addToWhitelist(@Body req: WhitelistAddReq): WhitelistEntryDTO

    @DELETE("policies/whitelist/{actorId}")
    suspend fun removeFromWhitelist(@Path("actorId") actorId: String)
}

/** Politica del usuario autenticado. */
data class PolicyDTO(
    val enabled: Boolean = true,                 // ¿Permite acceso a su HCE?
    val scope: String = "PERMANENT",             // PERMANENT | TEMPORAL
    val from: String? = null,                    // ISO-8601 (ej: 2025-11-10T00:00:00Z)
    val to: String? = null,                      // ISO-8601
    val whitelist: List<WhitelistEntryDTO> = emptyList(), // lista blanca de actores/centros
    // Campos tolerantes (por si backend suma info)
    val lastUpdatedAt: String? = null,
    val lastUpdatedBy: String? = null
)

/** Actor (médico/centro) candidato a habilitar. */
data class ActorDTO(
    val id: String,
    val name: String? = null,
    val type: String? = null,    // DOCTOR | CENTER | OTHER
    val doc: String? = null      // documento o matrícula, si aplica
)

/** Entrada en la whitelist del usuario. */
data class WhitelistEntryDTO(
    val actorId: String,
    val actorName: String? = null,
    val actorType: String? = null
)

/** Request para agregar un actor a la whitelist. */
data class WhitelistAddReq(
    val actorId: String
)
