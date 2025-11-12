package uy.edu.fing.tse.hcenapp.ui.history

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.core.net.AuditEntryDTO
import uy.edu.fing.tse.hcenapp.core.net.AuditRepository
import javax.inject.Inject

data class AccessHistoryState(
    val loading: Boolean = false,
    val items: List<AuditEntryDTO> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class AccessHistoryViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _state = MutableStateFlow(AccessHistoryState(loading = true))
    val state: StateFlow<AccessHistoryState> = _state

    private val repo by lazy { AuditRepository(appContext) }
    private var currentJob: Job? = null

    fun load(page: Int? = null, size: Int? = null) {
        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val data = repo.getMyAccess(page, size)
            _state.value = if (data.isEmpty()) {
                AccessHistoryState(loading = false, items = emptyList(), error = null)
            } else {
                AccessHistoryState(loading = false, items = data, error = null)
            }
        }
    }

    fun retry() = load()
}
