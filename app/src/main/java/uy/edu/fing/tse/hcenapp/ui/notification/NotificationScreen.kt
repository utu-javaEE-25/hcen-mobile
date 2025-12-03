package uy.edu.fing.tse.hcenapp.ui.notification

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
 * Pantalla para configurar las preferencias de notificaciones.
 * Totalmente alineada con NotificationsViewModel (versión nueva).
 */
@Composable
fun NotificationsScreen(
    vm: NotificationsViewModel = hiltViewModel()
) {
    val ui by vm.ui.collectAsState()
    val scope = rememberCoroutineScope()

    // Estados locales para edición del horario silencioso
    var quietStart by remember { mutableStateOf(ui.quietStart ?: "") }
    var quietEnd by remember { mutableStateOf(ui.quietEnd ?: "") }

    // Resync UI cuando cambie desde ViewModel
    LaunchedEffect(ui.quietStart, ui.quietEnd) {
        quietStart = ui.quietStart ?: ""
        quietEnd = ui.quietEnd ?: ""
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

        if (ui.loading) {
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
                text = if (ui.enabled)
                    stringResource(R.string.notifications_enabled)
                else
                    stringResource(R.string.notifications_disabled)
            )
            Switch(
                checked = ui.enabled,
                onCheckedChange = { value ->
                    vm.setEnabled(value)
                    vm.save()  // ahora save() no lleva parámetros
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
            val isChecked = ui.categories.contains(value)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label)

                Switch(
                    checked = isChecked,
                    onCheckedChange = { checked ->
                        val updated = if (checked) {
                            ui.categories + value
                        } else {
                            ui.categories - value
                        }
                        vm.setCategories(updated)
                        vm.save()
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
            value = quietStart,
            onValueChange = { quietStart = it },
            label = { Text(stringResource(R.string.notifications_quiet_start_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = quietEnd,
            onValueChange = { quietEnd = it },
            label = { Text(stringResource(R.string.notifications_quiet_end_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Botón Guardar
        Button(
            onClick = {
                try {
                    if (quietStart.isNotBlank()) LocalTime.parse(quietStart)
                    if (quietEnd.isNotBlank()) LocalTime.parse(quietEnd)

                    vm.setQuietStart(quietStart.ifBlank { null })
                    vm.setQuietEnd(quietEnd.ifBlank { null })
                    vm.save()

                } catch (e: DateTimeParseException) {
                    vm.clearError()
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(R.string.save))
        }

        // Error
        ui.error?.let {
            Text(
                text = it.ifBlank { stringResource(R.string.notifications_error) },
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
