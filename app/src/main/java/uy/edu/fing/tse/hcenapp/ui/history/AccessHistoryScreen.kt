package uy.edu.fing.tse.hcenapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.collectAsState
import uy.edu.fing.tse.hcenapp.R
import uy.edu.fing.tse.hcenapp.core.net.AuditEntryDTO
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Composable
fun AccessHistoryScreen(
    modifier: Modifier = Modifier,
    vm: AccessHistoryViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) {
        vm.load() // carga inicial
    }

    Surface(modifier = modifier.fillMaxSize()) {
        when {
            state.loading -> LoadingBox()
            state.items.isEmpty() && state.error == null -> EmptyBox()
            state.error != null -> ErrorBox(message = state.error.orEmpty(), onRetry = vm::retry)
            else -> HistoryList(state.items)
        }
    }
}

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyBox() {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.history_empty),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun ErrorBox(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message.ifBlank { stringResource(R.string.history_error) },
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
            Text(text = "Reintentar")
        }
    }
}

@Composable
private fun HistoryList(items: List<AuditEntryDTO>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp)
    ) {
        items(items) { item ->
            HistoryRow(item)
            Divider(modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
private fun HistoryRow(item: AuditEntryDTO) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = formatIso(item.timestamp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = item.action,
            style = MaterialTheme.typography.titleMedium
        )
        val secondary = buildString {
            if (!item.result.isNullOrBlank()) append("Resultado: ${item.result}  ")
            if (!item.resourceId.isNullOrBlank()) append("Recurso: ${item.resourceId}  ")
            if (!item.ip.isNullOrBlank()) append("IP: ${item.ip}")
        }.ifBlank { "-" }

        Text(
            text = secondary,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatIso(iso: String): String =
    try {
        val odt = OffsetDateTime.parse(iso)
        odt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    } catch (_: DateTimeParseException) {
        iso
    }
