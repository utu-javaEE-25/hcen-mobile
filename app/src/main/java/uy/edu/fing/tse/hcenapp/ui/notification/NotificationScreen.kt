package uy.edu.fing.tse.hcenapp.ui.notification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.R
import java.time.LocalTime
import java.time.format.DateTimeParseException

/**
 * Pantalla para configurar notificaciones móviles (activación, categorías, horario silencioso).
 * Versión final con validación de hora, sincronización de estado y botón Guardar.
 */
@Composable
fun NotificationsScreen(
    vm: NotificationsViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()

    // Estado local para edición de horas
    val quietStart = remember { mutableStateOf(state.quietStart ?: "") }
    val quietEnd = remember { mutableStateOf(state.quietEnd ?: "") }

    // Sincroniza campos cuando cambia el estado (evita desfasaje)
    LaunchedEffect(state.quietStart, state.quietEnd) {
        quietStart.value = state.quietStart ?: ""
        quietEnd.value = state.quietEnd ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.notifications_title),
            style = MaterialTheme.typography.titleLarge
        )

        if (state.loading) {
            CircularProgressIndicator()
            return@Column
        }

        // Activar/Desactivar notificaciones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (state.enabled)
                    stringResource(R.string.notifications_enabled)
                else
                    stringResource(R.string.notifications_disabled)
            )
            Switch(
                checked = state.enabled,
                onCheckedChange = {
                    vm.save(it, state.categories, state.quietStart, state.quietEnd)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        // Categorías
        Text(
            text = stringResource(R.string.notifications_categories_title),
            style = MaterialTheme.typography.bodyLarge
        )

        val allCategories = listOf(
            stringResource(R.string.notifications_category_docs) to "DOC",
            stringResource(R.string.notifications_category_security) to "SECURITY",
            stringResource(R.string.notifications_category_system) to "SYSTEM"
        )

        allCategories.forEach { (label, value) ->
            val isChecked = state.categories.contains(value)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = label, style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = isChecked,
                    onCheckedChange = { checked ->
                        val updated = if (checked) {
                            state.categories + value
                        } else {
                            state.categories - value
                        }
                        vm.save(state.enabled, updated, state.quietStart, state.quietEnd)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // Horario silencioso
        Text(
            text = stringResource(R.string.notifications_quiet_hours_title),
            style = MaterialTheme.typography.bodyLarge
        )

        OutlinedTextField(
            value = quietStart.value,
            onValueChange = { quietStart.value = it },
            label = { Text(stringResource(R.string.notifications_quiet_start_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = quietEnd.value,
            onValueChange = { quietEnd.value = it },
            label = { Text(stringResource(R.string.notifications_quiet_end_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Botón Guardar
        Button(
            onClick = {
                try {
                    if (quietStart.value.isNotBlank()) LocalTime.parse(quietStart.value)
                    if (quietEnd.value.isNotBlank()) LocalTime.parse(quietEnd.value)
                    vm.save(state.enabled, state.categories, quietStart.value, quietEnd.value)
                } catch (e: DateTimeParseException) {
                    vm.clearStatus()
                    vm.save(state.enabled, state.categories, state.quietStart, state.quietEnd)
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(R.string.save))
        }

        Spacer(modifier = Modifier.padding(vertical = 4.dp))

        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(onClick = { vm.clearStatus() }) {
                Text(stringResource(R.string.notifications_clear_status))
            }
        }

        // Mensajes de estado
        state.error?.let {
            Text(
                text = it.ifBlank { stringResource(R.string.notifications_error) },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (state.success) {
            Text(
                text = stringResource(R.string.notifications_saved),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
