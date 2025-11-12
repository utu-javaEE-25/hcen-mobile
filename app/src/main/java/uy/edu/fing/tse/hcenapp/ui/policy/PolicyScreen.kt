package uy.edu.fing.tse.hcenapp.ui.policy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import uy.edu.fing.tse.hcenapp.R
import uy.edu.fing.tse.hcenapp.util.DateTimeField

/**
 * Pantalla para gestionar políticas de acceso a la HCE:
 * - Activar/desactivar
 * - Permanente o Temporal con rango ISO-8601 (usando pickers)
 * - Lista blanca por actor
 */
@Composable
fun PolicyScreen(
    vm: PolicyViewModel = hiltViewModel()
) {
    val s by vm.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(stringResource(R.string.policy_title), style = MaterialTheme.typography.titleLarge)

        if (s.loading) {
            CircularProgressIndicator()
            return@Column
        }

        // Activar/desactivar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.policy_enable_label))
            Switch(
                checked = s.enabled,
                onCheckedChange = { vm.setEnabled(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        // Alcance
        Text(stringResource(R.string.policy_scope_title), style = MaterialTheme.typography.titleMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = s.scope == "PERMANENT",
                onClick = { vm.setScope("PERMANENT") }
            )
            Text(stringResource(R.string.policy_scope_permanent))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = s.scope == "TEMPORAL",
                onClick = { vm.setScope("TEMPORAL") }
            )
            Text(stringResource(R.string.policy_scope_temporal))
        }

        if (s.scope == "TEMPORAL") {
            DateTimeField(
                label = stringResource(R.string.policy_scope_from_label),
                valueIsoUtc = s.fromIso,
                onChange = { vm.setFromIso(it) }
            )
            DateTimeField(
                label = stringResource(R.string.policy_scope_to_label),
                valueIsoUtc = s.toIso,
                onChange = { vm.setToIso(it) }
            )
        }

        Divider()

        // Whitelist
        Text(stringResource(R.string.policy_whitelist_title), style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = s.query,
            onValueChange = { vm.searchActors(it) },
            label = { Text(stringResource(R.string.policy_whitelist_search_label)) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        if (s.searching) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(stringResource(R.string.policy_whitelist_searching), style = MaterialTheme.typography.bodySmall)
            }
        }

        // Resultados de búsqueda
        s.results.forEach { actor ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${actor.name ?: actor.id} ${actor.type?.let { "• $it" } ?: ""}")
                TextButton(onClick = { vm.addToWhitelist(actor) }) {
                    Text(stringResource(R.string.policy_whitelist_add))
                }
            }
        }

        // Entradas actuales de la whitelist
        if (s.whitelist.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.policy_whitelist_enabled_list), style = MaterialTheme.typography.bodyLarge)
            s.whitelist.forEach { w ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${w.actorName ?: w.actorId} ${w.actorType?.let { "• $it" } ?: ""}")
                    TextButton(onClick = { vm.removeFromWhitelist(w.actorId) }) {
                        Text(stringResource(R.string.policy_whitelist_remove))
                    }
                }
            }
        }

        // Acciones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { vm.clearStatus() }) { Text(stringResource(R.string.policy_clear)) }
            Button(
                onClick = { vm.save() },
                enabled = !s.saving
            ) {
                Text(if (s.saving) stringResource(R.string.policy_saving) else stringResource(R.string.policy_save))
            }
        }

        // Mensajes
        s.error?.let {
            val msg = when (it) {
                "No se pudieron cargar tus políticas de acceso." ->
                    stringResource(R.string.policy_error_load)
                "No se pudo guardar la política." ->
                    stringResource(R.string.policy_error_save)
                "No se pudo agregar a la lista blanca." ->
                    stringResource(R.string.policy_error_add)
                "No se pudo quitar de la lista blanca." ->
                    stringResource(R.string.policy_error_remove)
                "La fecha/hora 'hasta' debe ser posterior a 'desde'." ->
                    stringResource(R.string.policy_error_range)
                "Debés indicar el rango de fechas (desde y hasta) para acceso temporal." ->
                    stringResource(R.string.policy_error_range_missing)
                else -> it
            }
            Text(msg, color = MaterialTheme.colorScheme.error)
        }
        if (s.success) {
            Text(stringResource(R.string.policy_saved), color = MaterialTheme.colorScheme.primary)
        }
    }
}
