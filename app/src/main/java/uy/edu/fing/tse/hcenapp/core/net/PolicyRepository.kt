package uy.edu.fing.tse.hcenapp.core.net

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository para Políticas de Acceso (HCE):
 * - Orquesta llamadas a PolicyApi con try/catch seguros.
 * - Expone un modelo estable a la capa UI.
 * - Permite fallback o normalización si el backend cambia campos.
 */
class PolicyRepository(private val context: Context) {

    private val api by lazy { ApiClient.create(context, PolicyApi::class.java) }

    // ---------------------------
    // Carga/actualización política
    // ---------------------------

    suspend fun getMyPolicy(): PolicyDTO? = withContext(Dispatchers.IO) {
        runCatching { api.getMyPolicy() }
            .onFailure { Log.e("PolicyRepository", "Error getMyPolicy()", it) }
            .getOrNull()
            ?.normalize()
    }

    suspend fun updateMyPolicy(policy: PolicyDTO): PolicyDTO? = withContext(Dispatchers.IO) {
        runCatching { api.updateMyPolicy(policy.normalize()) }
            .onFailure { Log.e("PolicyRepository", "Error updateMyPolicy()", it) }
            .getOrNull()
            ?.normalize()
    }

    // ---------------------------
    // Whitelist
    // ---------------------------

    suspend fun searchActors(query: String, limit: Int = 20): List<ActorDTO> =
        withContext(Dispatchers.IO) {
            runCatching { api.searchActors(query, limit) }
                .onFailure { Log.e("PolicyRepository", "Error searchActors('$query')", it) }
                .getOrDefault(emptyList())
        }

    suspend fun addWhitelist(actorId: String): WhitelistEntryDTO? = withContext(Dispatchers.IO) {
        runCatching { api.addToWhitelist(WhitelistAddReq(actorId)) }
            .onFailure { Log.e("PolicyRepository", "Error addWhitelist($actorId)", it) }
            .getOrNull()
    }

    suspend fun removeWhitelist(actorId: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { api.removeFromWhitelist(actorId) }
            .onFailure { Log.e("PolicyRepository", "Error removeWhitelist($actorId)", it) }
            .isSuccess
    }

    // ---------------------------
    // Helpers de normalización
    // ---------------------------

    /**
     * Garantiza consistencia del modelo aunque el backend varíe nombres opcionales.
     * - scope por defecto "PERMANENT"
     * - whitelist nunca null
     */
    private fun PolicyDTO.normalize(): PolicyDTO {
        val normalizedScope = when (scope.uppercase()) {
            "TEMPORAL", "TEMP", "RANGE" -> "TEMPORAL"
            else -> "PERMANENT"
        }
        return copy(
            scope = normalizedScope,
            whitelist = whitelist.orEmpty()
        )
    }
}
