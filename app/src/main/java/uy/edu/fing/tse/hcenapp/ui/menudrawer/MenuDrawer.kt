package uy.edu.fing.tse.hcenapp.ui.menudrawer

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MenuDrawer(
    onNavigate: (String) -> Unit
) {
    ModalDrawerSheet {
        Text(
            text = "Menú principal",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        NavigationDrawerItem(
            label = { Text("Resumen") },
            selected = false,
            onClick = { onNavigate("resumen") }
        )
        NavigationDrawerItem(
            label = { Text("Historial") },
            selected = false,
            onClick = { onNavigate("historial") }
        )
        NavigationDrawerItem(
            label = { Text("Configuración") },
            selected = false,
            onClick = { onNavigate("configuracion") }
        )
    }
}