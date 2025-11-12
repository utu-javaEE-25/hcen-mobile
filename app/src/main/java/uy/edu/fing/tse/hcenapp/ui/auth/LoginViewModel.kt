package uy.edu.fing.tse.hcenapp.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import uy.edu.fing.tse.hcenapp.auth.OidcService
import uy.edu.fing.tse.hcenapp.auth.TokenStore
import javax.inject.Inject

data class LoginUiState(
    val loading: Boolean = false,
    val error: String? = null
)

/**
 * Maneja el inicio de sesión con idUruguay.
 * - startAuthorization() abre el navegador con /authorize
 * - El callback lo maneja AuthRedirectActivity
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _ui = MutableStateFlow(LoginUiState())
    val ui: StateFlow<LoginUiState> = _ui

    private val oidc by lazy { OidcService(appContext) }
    private val tokenStore by lazy { TokenStore(appContext) }

    fun startAuthorization() {
        _ui.value = LoginUiState(loading = true, error = null)
        // Abre Custom Tabs con /authorize (el resultado vuelve por deep link)
        oidc.startAuthorization()
        // La UI queda en "loading" hasta que el callback complete (y MainActivity se re-dibuje)
    }

    fun hasSession(): Boolean = tokenStore.hasValidSession()

    fun clearError() {
        _ui.value = _ui.value.copy(error = null)
    }
}
