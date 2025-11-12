package uy.edu.fing.tse.hcenapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.ui.menudrawer.MenuDrawer
import uy.edu.fing.tse.hcenapp.ui.notification.NotificationsScreen
import uy.edu.fing.tse.hcenapp.ui.profile.ProfileScreen

/**
 * HomeScreen — pantalla principal tras login.
 * Muestra el TopAppBar, Drawer y accesos rápidos a Perfil, Notificaciones,
 * Historial, documento demo y Políticas de acceso a HCE.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenHistory: () -> Unit = {},
    onOpenDocDemo: () -> Unit = {},
    onOpenPolicies: () -> Unit = {} // nuevo callback
) {
    var showProfile by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MenuDrawer { destination ->
                println("Navegar a: $destination")
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Inicio") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Menú"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showNotifications = true }) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notificaciones"
                            )
                        }
                        IconButton(onClick = { showProfile = true }) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = "Perfil de usuario"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Inicio - Bienvenido", fontSize = 24.sp)

                    // 🔹 Botón para ir al Historial de accesos
                    Button(
                        onClick = onOpenHistory,
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "Historial de accesos"
                        )
                        Text(
                            text = "Ver historial de accesos",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    // 🔹 Botón de QA: abrir documento demo
                    Button(
                        onClick = onOpenDocDemo,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text("Abrir documento demo (ID 123)")
                    }

                    // 🔹 Nuevo botón: Políticas de acceso
                    Button(
                        onClick = onOpenPolicies,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Gavel,
                            contentDescription = "Políticas de acceso"
                        )
                        Text(
                            text = "Políticas de acceso",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            // Diálogo de Perfil
            if (showProfile) {
                AlertDialog(
                    onDismissRequest = { showProfile = false },
                    title = { Text("Perfil") },
                    text = { ProfileScreen() },
                    confirmButton = {
                        TextButton(onClick = { showProfile = false }) {
                            Text("Cerrar")
                        }
                    }
                )
            }

            // Diálogo de Notificaciones
            if (showNotifications) {
                AlertDialog(
                    onDismissRequest = { showNotifications = false },
                    title = { Text("Notificaciones") },
                    text = { NotificationsScreen() },
                    confirmButton = {
                        TextButton(onClick = { showNotifications = false }) {
                            Text("Cerrar")
                        }
                    }
                )
            }
        }
    }
}
