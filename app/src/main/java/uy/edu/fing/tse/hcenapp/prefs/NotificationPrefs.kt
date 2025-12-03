package uy.edu.fing.tse.hcenapp.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Manejo centralizado de preferencias de notificaciones:
 * - enabled
 * - categories
 * - quietStart / quietEnd (HH:mm)
 *
 * Expone:
 *  - NotificationPrefs.Model
 *  - getPrefs(context): Flow<Model>
 *  - read(context): Model   (suspend)
 *  - write(context, model): Unit  (suspend)
 *  - isQuietNow(model): Boolean
 */

private val Context.dataStore by preferencesDataStore("notification_prefs")

object NotificationPrefs {

    data class Model(
        val enabled: Boolean = true,
        val categories: Set<String> = emptySet(),
        val quietStart: String? = null, // formato "HH:mm" o null
        val quietEnd: String? = null    // formato "HH:mm" o null
    )

    private val KEY_ENABLED = booleanPreferencesKey("enabled")
    private val KEY_CATEGORIES = stringSetPreferencesKey("categories")
    private val KEY_QUIET_START = stringPreferencesKey("quiet_start")
    private val KEY_QUIET_END = stringPreferencesKey("quiet_end")

    /**
     * Flow reactivo de preferencias (para ViewModels / UI).
     */
    fun getPrefs(context: Context): Flow<Model> =
        context.dataStore.data.map { prefs ->
            Model(
                enabled = prefs[KEY_ENABLED] ?: true,
                categories = prefs[KEY_CATEGORIES] ?: emptySet(),
                quietStart = prefs[KEY_QUIET_START],
                quietEnd = prefs[KEY_QUIET_END]
            )
        }

    /**
     * Lectura directa (suspend) para uso en Services / BootReceiver, etc.
     */
    suspend fun read(context: Context): Model =
        getPrefs(context).first()

    /**
     * Escritura completa de las preferencias.
     */
    suspend fun write(
        context: Context,
        model: Model
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ENABLED] = model.enabled
            prefs[KEY_CATEGORIES] = model.categories

            if (model.quietStart != null) {
                prefs[KEY_QUIET_START] = model.quietStart
            } else {
                prefs.remove(KEY_QUIET_START)
            }

            if (model.quietEnd != null) {
                prefs[KEY_QUIET_END] = model.quietEnd
            } else {
                prefs.remove(KEY_QUIET_END)
            }
        }
    }

    /**
     * Determina si "ahora" está dentro de la franja de silencio configurada.
     * Si no hay franja configurada, devuelve false.
     *
     * Formato esperado: HH:mm (ej: "22:30")
     */
    fun isQuietNow(prefs: Model): Boolean {
        val startStr = prefs.quietStart
        val endStr = prefs.quietEnd

        if (startStr.isNullOrBlank() || endStr.isNullOrBlank()) {
            return false
        }

        return try {
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val now = LocalTime.now()
            val start = LocalTime.parse(startStr, formatter)
            val end = LocalTime.parse(endStr, formatter)

            if (start <= end) {
                // Franja normal (ej: 22:00 - 23:30)
                now >= start && now <= end
            } else {
                // Franja que pasa por medianoche (ej: 22:00 - 06:00)
                now >= start || now <= end
            }
        } catch (_: Exception) {
            false
        }
    }
}
