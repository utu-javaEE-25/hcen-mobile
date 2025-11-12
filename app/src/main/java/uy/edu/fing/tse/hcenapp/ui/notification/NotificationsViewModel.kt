package uy.edu.fing.tse.hcenapp.ui.notification

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.core.net.DeviceRepository
import uy.edu.fing.tse.hcenapp.core.net.NotificationPrefsDTO
import uy.edu.fing.tse.hcenapp.prefs.NotificationPrefs
import javax.inject.Inject

data class NotificationsUiState(
    val loading: Boolean = false,
    val enabled: Boolean = true,
    val categories: List<String> = emptyList(),
    val quietStart: String? = null,
    val quietEnd: String? = null,
    val error: String? = null,
    val success: Boolean = false
)

/**
 * ViewModel para Configuración de Notificaciones.
 * Carga las preferencias del backend (o local) y las guarda tanto en DataStore como en el backend.
 * Incluye manejo de errores y estados de éxito para feedback en UI.
 */
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationsUiState(loading = true))
    val state: StateFlow<NotificationsUiState> = _state

    private val repo by lazy { DeviceRepository(appContext) }

    init {
        load()
    }

    /** Carga las preferencias desde el backend o, en su defecto, desde DataStore local. */
    fun load() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(loading = true, success = false)
                val remote = repo.getPrefs()

                val prefs = if (remote != null) {
                    NotificationPrefs.Model(
                        enabled = remote.enabled,
                        categories = remote.categories,
                        quietStart = remote.quietStart,
                        quietEnd = remote.quietEnd
                    )
                } else {
                    NotificationPrefs.read(appContext)
                }

                _state.value = NotificationsUiState(
                    loading = false,
                    enabled = prefs.enabled,
                    categories = prefs.categories,
                    quietStart = prefs.quietStart,
                    quietEnd = prefs.quietEnd
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Error al cargar preferencias"
                )
            }
        }
    }

    /** Guarda las preferencias en DataStore y las sincroniza con el backend. */
    fun save(enabled: Boolean, categories: List<String>, quietStart: String?, quietEnd: String?) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(loading = true, success = false)
                val model = NotificationPrefs.Model(enabled, categories, quietStart, quietEnd)

                // Guardado local inmediato
                NotificationPrefs.write(appContext, model)

                // Sincronización remota
                repo.savePrefs(NotificationPrefsDTO(enabled, categories, quietStart, quietEnd))

                _state.value = _state.value.copy(
                    loading = false,
                    success = true,
                    error = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Error al guardar preferencias",
                    success = false
                )
            }
        }
    }

    /** Limpia los mensajes de estado (éxito o error). */
    fun clearStatus() {
        _state.value = _state.value.copy(error = null, success = false)
    }

    /** Permite setear un error directamente desde la UI (por ejemplo, validación de hora). */
    fun setError(msg: String) {
        _state.value = _state.value.copy(error = msg, success = false)
    }
}
