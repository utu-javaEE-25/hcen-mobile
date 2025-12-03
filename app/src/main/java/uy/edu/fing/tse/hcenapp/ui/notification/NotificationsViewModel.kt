package uy.edu.fing.tse.hcenapp.ui.notification

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.core.net.DeviceRepository
import uy.edu.fing.tse.hcenapp.core.net.NotificationPrefsDTO
import uy.edu.fing.tse.hcenapp.prefs.NotificationPrefs
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    // Creamos el repo nosotros, NO se lo pedimos a Hilt
    private val deviceRepo = DeviceRepository(appContext)

    /**
     * Estado UI
     */
    data class UiState(
        val enabled: Boolean = true,
        val categories: Set<String> = emptySet(),
        val quietStart: String? = null,
        val quietEnd: String? = null,
        val loading: Boolean = false,
        val error: String? = null
    )

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    init {
        // Cargar prefs locales al iniciar el ViewModel
        viewModelScope.launch {
            NotificationPrefs.getPrefs(appContext).collect { prefs ->
                _ui.value = _ui.value.copy(
                    enabled = prefs.enabled,
                    categories = prefs.categories,
                    quietStart = prefs.quietStart,
                    quietEnd = prefs.quietEnd
                )
            }
        }
    }

    /**
     * Actualización de valores en UI
     */
    fun setEnabled(value: Boolean) {
        _ui.value = _ui.value.copy(enabled = value)
    }

    fun setCategories(value: Set<String>) {
        _ui.value = _ui.value.copy(categories = value)
    }

    fun setQuietStart(value: String?) {
        _ui.value = _ui.value.copy(quietStart = value)
    }

    fun setQuietEnd(value: String?) {
        _ui.value = _ui.value.copy(quietEnd = value)
    }

    /**
     * Guardar en DataStore + backend
     */
    fun save() {
        viewModelScope.launch {
            try {
                _ui.value = _ui.value.copy(loading = true)

                val model = NotificationPrefs.Model(
                    enabled = _ui.value.enabled,
                    categories = _ui.value.categories,
                    quietStart = _ui.value.quietStart,
                    quietEnd = _ui.value.quietEnd
                )

                // Guardar local
                NotificationPrefs.write(appContext, model)

                // Guardar backend → requiere List<String>
                deviceRepo.savePrefs(
                    NotificationPrefsDTO(
                        enabled = model.enabled,
                        categories = model.categories.toList(),
                        quietStart = model.quietStart,
                        quietEnd = model.quietEnd
                    )
                )

            } catch (e: Exception) {
                _ui.value = _ui.value.copy(error = e.message)
            } finally {
                _ui.value = _ui.value.copy(loading = false)
            }
        }
    }

    fun clearError() {
        _ui.value = _ui.value.copy(error = null)
    }
}
