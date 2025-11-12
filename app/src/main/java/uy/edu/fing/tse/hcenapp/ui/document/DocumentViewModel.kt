package uy.edu.fing.tse.hcenapp.ui.document

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.core.net.DocumentMetaDTO
import uy.edu.fing.tse.hcenapp.core.net.DocumentRepository
import java.io.File
import javax.inject.Inject

data class DocumentUiState(
    val loadingMeta: Boolean = false,
    val loadingPdf: Boolean = false,
    val meta: DocumentMetaDTO? = null,
    val file: File? = null,
    val error: String? = null
)

@HiltViewModel
class DocumentViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _state = MutableStateFlow(DocumentUiState())
    val state: StateFlow<DocumentUiState> = _state

    private val repo by lazy { DocumentRepository(appContext) }

    fun load(docId: String) {
        viewModelScope.launch {
            _state.value = DocumentUiState(loadingMeta = true, loadingPdf = false, meta = null, file = null, error = null)

            // 1) Metadatos
            val meta = repo.fetchMeta(docId)
            if (meta == null) {
                _state.value = _state.value.copy(loadingMeta = false, error = "No se pudieron obtener los metadatos del documento.")
                return@launch
            }
            _state.value = _state.value.copy(loadingMeta = false, meta = meta, loadingPdf = true, error = null)

            // 2) Descarga PDF a cache
            val file = repo.downloadPdfToCache(docId, meta.resolvedFileName())
            if (file == null) {
                _state.value = _state.value.copy(loadingPdf = false, error = "Error al descargar el documento.")
                return@launch
            }

            _state.value = _state.value.copy(loadingPdf = false, file = file, error = null)
        }
    }

    fun retry(docId: String) {
        load(docId)
    }

    /** Limpia el archivo en cache (si querés usarlo al cerrar sesión o al salir del visor). */
    fun clearCache() {
        repo.clearCache()
    }
}
