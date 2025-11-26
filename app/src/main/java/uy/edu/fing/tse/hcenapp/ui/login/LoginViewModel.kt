package uy.edu.fing.tse.hcenapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.data.network.AuthApi
import javax.inject.Inject

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authApi: AuthApi
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    // Lógica de autenticación
    fun getLoginUrl(): String {
        return "${AuthConfig.AUTH_ENDPOINT}?" +
                "response_type=code&" +
                "scope=${AuthConfig.SCOPE}+&" +
                "client_id=${AuthConfig.CLIENT_ID}&" +
                "state=asdf934087&"+
                "redirect_uri=${AuthConfig.REDIRECT_URI}"
    }

    fun handleAuthCode(code: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val response = authApi.getAccessToken(
                    grantType = "authorization_code",
                    code = code,
                    redirectUri = AuthConfig.REDIRECT_URI,
                    clientId = AuthConfig.CLIENT_ID,
                    clientSecret = AuthConfig.CLIENT_SECRET
                )
                println("Token received: ${response.accessToken}")
                _loginState.value = LoginState.Success(response.accessToken)
            } catch (e: Exception) {
                e.printStackTrace()
                println("Error exchanging token: ${e.message}")
                _loginState.value = LoginState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val token: String) : LoginState()
    data class Error(val message: String) : LoginState()
}
