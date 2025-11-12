package uy.edu.fing.tse.hcenapp.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import uy.edu.fing.tse.hcenapp.R

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    vm: LoginViewModel = hiltViewModel()
) {
    val snackbarHost = remember { SnackbarHostState() }
    val ui by vm.ui.collectAsState()

    // Mostrar errores como snackbar cuando aparezcan
    LaunchedEffect(Unit) {
        vm.ui
            .collectLatest { state ->
                state.error?.let { msg ->
                    snackbarHost.showSnackbar(message = msg)
                    vm.clearError()
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        Button(
            enabled = !ui.loading,
            onClick = { vm.startAuthorization() }
        ) {
            Text(text = stringResource(R.string.login_button_gubuy))
        }

        if (ui.loading) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 24.dp))
            Text(
                text = stringResource(R.string.login_loading),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        SnackbarHost(hostState = snackbarHost)
    }
}
