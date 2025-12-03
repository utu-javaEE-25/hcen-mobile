package uy.edu.fing.tse.hcenapp.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import uy.edu.fing.tse.hcenapp.R

/**
 * Pantalla simplificada de historial.
 * - Evita ViewModel, Flow, estados complejos.
 * - Muestra texto general.
 */
@Composable
fun AccessHistoryScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.history_empty),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
