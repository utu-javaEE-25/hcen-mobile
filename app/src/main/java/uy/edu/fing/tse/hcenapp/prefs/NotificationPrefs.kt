package uy.edu.fing.tse.hcenapp.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalTime

/**
 * DataStore de preferencias de notificaciones en el dispositivo.
 * - enabled: activar/desactivar
 * - categories: lista (persistida como CSV)
 * - quietStart/quietEnd: "HH:mm" (hora local)
 */
object NotificationPrefs {

    private const val DS_NAME = "hcen_notification_prefs"
    private val Context.dataStore by preferencesDataStore(name = DS_NAME)

    private val KEY_ENABLED = booleanPreferencesKey("enabled")
    private val KEY_CATEGORIES = stringPreferencesKey("categories_csv") // ej: "DOC,SYSTEM"
    private val KEY_QUIET_START = stringPreferencesKey("quiet_start")   // "22:00"
    private val KEY_QUIET_END = stringPreferencesKey("quiet_end")       // "07:00"

    data class Model(
        val enabled: Boolean = true,
        val categories: List<String> = emptyList(),
        val quietStart: String? = null,
        val quietEnd: String? = null
    )

    suspend fun read(context: Context): Model {
        val flow = context.dataStore.data.map { prefs ->
            Model(
                enabled = prefs[KEY_ENABLED] ?: true,
                categories = (prefs[KEY_CATEGORIES] ?: "").split(',').map { it.trim() }.filter { it.isNotBlank() },
                quietStart = prefs[KEY_QUIET_START],
                quietEnd = prefs[KEY_QUIET_END]
            )
        }
        return flow.first()
    }

    suspend fun write(context: Context, model: Model) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ENABLED] = model.enabled
            prefs[KEY_CATEGORIES] = model.categories.joinToString(",")
            model.quietStart?.let { prefs[KEY_QUIET_START] = it } ?: run { prefs.remove(KEY_QUIET_START) }
            model.quietEnd?.let { prefs[KEY_QUIET_END] = it } ?: run { prefs.remove(KEY_QUIET_END) }
        }
    }

    /** Devuelve true si la hora local actual cae dentro del rango silencioso configurado. */
    fun isQuietNow(model: Model): Boolean {
        val start = model.quietStart?.let(runCatching { LocalTime.parse(it) }::getOrNull)
        val end = model.quietEnd?.let(runCatching { LocalTime.parse(it) }::getOrNull)
        if (start == null || end == null) return false

        val now = LocalTime.now()
        return if (start <= end) {
            // Rango normal en el mismo día (ej: 22:00 - 23:30)
            now >= start && now <= end
        } else {
            // Rango que cruza medianoche (ej: 22:00 - 07:00)
            now >= start || now <= end
        }
    }
}
