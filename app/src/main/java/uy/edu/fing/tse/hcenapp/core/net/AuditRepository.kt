package uy.edu.fing.tse.hcenapp.core.net

import android.content.Context
import android.util.Log

/**
 * AuditRepository — encapsula la lógica de obtención del historial de accesos.
 * Usa ApiClient (que agrega automáticamente el Authorization: Bearer <token>).
 */
class AuditRepository(private val context: Context) {

    private val api by lazy { ApiClient.create(context, AuditApi::class.java) }

    /**
     * Obtiene historial de accesos del usuario autenticado.
     * Soporta backend con lista simple o wrapper paginado.
     */
    suspend fun getMyAccess(page: Int? = null, size: Int? = null): List<AuditEntryDTO> {
        return try {
            if (page != null || size != null) {
                api.listMyAccessPaged(page ?: 0, size ?: 20).content
            } else {
                // Intentamos lista simple y si falla, probamos paginado
                runCatching { api.listMyAccessSimple() }
                    .getOrElse {
                        Log.d("AuditRepository", "listMyAccessSimple() falló → intento paginado: ${it.message}")
                        api.listMyAccessPaged(0, 20).content
                    }
            }
        } catch (e: Exception) {
            Log.e("AuditRepository", "Error obteniendo historial de accesos", e)
            emptyList()
        }
    }
}
