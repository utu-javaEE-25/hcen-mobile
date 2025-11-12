package uy.edu.fing.tse.hcenapp.ui.policy

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.core.net.ActorDTO
import uy.edu.fing.tse.hcenapp.core.net.PolicyDTO
import uy.edu.fing.tse.hcenapp.core.net.PolicyRepository
import uy.edu.fing.tse.hcenapp.core.net.WhitelistEntryDTO
import java.time.Instant
import javax.inject.Inject

data class PolicyUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val enabled: Boolean = true,
    val scope: String = "PERMANENT", // PERMANENT | TEMPORAL
    val fromIso: String? = null,     // ISO-8601 (UTC) ej: 2025-11-11T00:00:00Z
    val toIso: String? = null,
    val whitelist: List<WhitelistEntryDTO> = emptyList(),

    // Búsqueda de actores
    val query: String = "",
    val searching: Boolean = false,
    val results: List<ActorDTO> = emptyList(),

    // Mensajes
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class PolicyViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val repo by lazy { PolicyRepository(appContext) }

    private val _state = MutableStateFlow(PolicyUiState())
    val state: StateFlow<PolicyUiState> = _state

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, success = false)
            val remote = repo.getMyPolicy()
            if (remote == null) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = "No se pudieron cargar tus políticas de acceso."
                )
                return@launch
            }
            _state.value = _state.value.copy(
                loading = false,
                enabled = remote.enabled,
                scope = remote.scope,
                fromIso = remote.from,
                toIso = remote.to,
                whitelist = remote.whitelist,
                error = null,
                success = false
            )
        }
    }

    fun save() {
        val s = _state.value
        // Validaciones mínimas
        if (s.scope == "TEMPORAL") {
            if (s.fromIso.isNullOrBlank() || s.toIso.isNullOrBlank()) {
                _state.value = _state.value.copy(
                    error = "Debés indicar el rango de fechas (desde y hasta) para acceso temporal.",
                    success = false
                )
                return
            }
            // Validar orden (silenciosa: si parsea mal, backend validará igual)
            runCatching {
                val f = Instant.parse(s.fromIso)
                val t = Instant.parse(s.toIso)
                if (t.isBefore(f)) {
                    _state.value = _state.value.copy(
                        error = "La fecha/hora 'hasta' debe ser posterior a 'desde'.",
                        success = false
                    )
                    return
                }
            }
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(saving = true, error = null, success = false)
            val updated = repo.updateMyPolicy(
                PolicyDTO(
                    enabled = s.enabled,
                    scope = s.scope,
                    from = s.fromIso,
                    to = s.toIso,
                    whitelist = s.whitelist
                )
            )
            _state.value = if (updated == null) {
                _state.value.copy(saving = false, error = "No se pudo guardar la política.", success = false)
            } else {
                _state.value.copy(
                    saving = false,
                    enabled = updated.enabled,
                    scope = updated.scope,
                    fromIso = updated.from,
                    toIso = updated.to,
                    whitelist = updated.whitelist,
                    error = null,
                    success = true
                )
            }
        }
    }

    fun setEnabled(value: Boolean) {
        _state.value = _state.value.copy(enabled = value, success = false, error = null)
    }

    fun setScope(value: String) {
        val normalized = when (value.uppercase()) {
            "TEMP", "TEMPORAL", "RANGE" -> "TEMPORAL"
            else -> "PERMANENT"
        }
        _state.value = _state.value.copy(scope = normalized, success = false, error = null)
    }

    fun setFromIso(value: String) {
        _state.value = _state.value.copy(fromIso = value.trim(), success = false, error = null)
    }

    fun setToIso(value: String) {
        _state.value = _state.value.copy(toIso = value.trim(), success = false, error = null)
    }

    fun searchActors(q: String) {
        _state.value = _state.value.copy(query = q, searching = true, error = null, success = false)
        viewModelScope.launch {
            val list = if (q.isBlank()) emptyList() else repo.searchActors(q)
            _state.value = _state.value.copy(results = list, searching = false)
        }
    }

    fun addToWhitelist(actor: ActorDTO) {
        viewModelScope.launch {
            val added = repo.addWhitelist(actor.id)
            if (added == null) {
                _state.value = _state.value.copy(error = "No se pudo agregar a la lista blanca.", success = false)
                return@launch
            }
            _state.value = _state.value.copy(
                whitelist = (_state.value.whitelist + added).distinctBy { it.actorId },
                error = null,
                success = false
            )
        }
    }

    fun removeFromWhitelist(actorId: String) {
        viewModelScope.launch {
            val ok = repo.removeWhitelist(actorId)
            if (!ok) {
                _state.value = _state.value.copy(error = "No se pudo quitar de la lista blanca.", success = false)
                return@launch
            }
            _state.value = _state.value.copy(
                whitelist = _state.value.whitelist.filterNot { it.actorId == actorId },
                error = null,
                success = false
            )
        }
    }

    fun clearStatus() {
        _state.value = _state.value.copy(error = null, success = false)
    }
}
