package uy.edu.fing.tse.hcenapp.util

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Calendar

/**
 * Campo compuesto que permite elegir fecha y hora y devuelve un ISO-8601 en UTC (Instant).
 * Ejemplo de salida: 2025-11-11T00:00:00Z
 */
@Composable
fun DateTimeField(
    label: String,
    valueIsoUtc: String?,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val ctx = LocalContext.current

    // Estado local visible en el campo
    val formatter = remember { DateTimeFormatter.ISO_INSTANT }
    var text by remember(valueIsoUtc) {
        mutableStateOf(valueIsoUtc.orEmpty())
    }

    OutlinedTextField(
        value = text,
        onValueChange = { /* readOnly visual, cambios por picker */ },
        label = { Text(label) },
        singleLine = true,
        readOnly = true,
        modifier = modifier,
        trailingIcon = {
            IconButton(onClick = {
                // Punto de partida: si hay valor, parsear; si no, ahora
                val baseInstant = runCatching { Instant.parse(valueIsoUtc) }
                    .getOrElse { Instant.now() }
                val baseZoned = baseInstant.atZone(ZoneId.systemDefault())

                val year = baseZoned.year
                val month = baseZoned.monthValue - 1 // DatePicker usa 0-11
                val day = baseZoned.dayOfMonth
                val hour = baseZoned.hour
                val minute = baseZoned.minute

                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                }

                DatePickerDialog(
                    ctx,
                    { _, y, m, d ->
                        // Tras elegir fecha, pedir hora
                        TimePickerDialog(
                            ctx,
                            { _, h, min ->
                                val local = LocalDateTime.of(
                                    LocalDate.of(y, m + 1, d),
                                    LocalTime.of(h, min)
                                )
                                // Convertir a UTC
                                val instant = local.atZone(ZoneId.systemDefault()).toInstant()
                                val iso = formatter.format(instant)
                                text = iso
                                onChange(iso)
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            }) {
                Icon(imageVector = Icons.Filled.EditCalendar, contentDescription = "Cambiar fecha y hora")
            }
        }
    )
}
