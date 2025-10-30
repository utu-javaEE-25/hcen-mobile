package uy.edu.fing.tse.hcenapp.ui.home

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uy.edu.fing.tse.hcenapp.ui.menudrawer.MenuDrawer
import uy.edu.fing.tse.hcenapp.ui.notification.NotificationsScreen
import uy.edu.fing.tse.hcenapp.ui.profile.ProfileScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var showProfile by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Simulamos datos de documentos clínicos
    val documents = remember {
        listOf(
            ClinicalDocument(
                id = 1,
                title = "Consulta con cardiólogo",
                date = "15/10/2025",
                center = "Centro Médico Punta Carretas",
                summary = "Control rutinario de presión y ECG normal.",
                details = "El paciente se presentó sin síntomas. ECG normal. Se recomienda control en 6 meses."
            ),
            ClinicalDocument(
                id = 2,
                title = "Análisis de laboratorio",
                date = "05/09/2025",
                center = "Laboratorio Pasteur",
                summary = "Colesterol y glucosa dentro de los rangos normales.",
                details = "Perfil lipídico y glucosa en ayunas normales. No requiere medicación adicional."
            ),
            ClinicalDocument(
                id = 3,
                title = "Consulta con dermatólogo",
                date = "20/08/2025",
                center = "Clínica SkinCare",
                summary = "Chequeo de lunares sin hallazgos sospechosos.",
                details = "No se observaron lesiones sospechosas. Se recomienda revisión anual."
            )
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MenuDrawer { destination ->
                println("Navegar a: $destination") // futuro: navegación real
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
            // Contenido principal: lista de documentos
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(documents) { document ->
                    ClinicalDocumentCard(document)
                }
            }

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
//
//    val TAG = "FCM_Token_Debug"
//
//    @Composable
//    fun PrintFirebaseToken(modifier: Modifier = Modifier) {
//        // 1. GESTIÓN DE ESTADO
//        var fcmToken by remember { mutableStateOf<String?>("Token no solicitado") }
//        var isFetching by remember { mutableStateOf(false) }
//
//        // 2. FUNCIÓN PARA SOLICITAR EL TOKEN ASÍNCRONAMENTE
//        val fetchToken: () -> Unit = {
//            isFetching = true // Iniciar carga
//            fcmToken = "Solicitando..."
//
//            FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
//                isFetching = false // Finalizar carga
//
//                if (!task.isSuccessful) {
//                    Log.w(TAG, "Fetching FCM registration token failed", task.exception)
//                    fcmToken = "ERROR al obtener token"
//                    return@OnCompleteListener
//                }
//
//                // Obtener nuevo token y actualizar el estado
//                val token = task.result
//                fcmToken = token
//                Log.d(TAG, "FCM Token: $token")
//            })
//        }
//
//        // 3. ESTRUCTURA DE UI
//        Column(
//            modifier = modifier
//                .fillMaxSize()
//                .padding(24.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//
//            Button(
//                onClick = fetchToken, // Llama a la función asíncrona al hacer clic
//                enabled = !isFetching // Deshabilita el botón mientras se está cargando
//            ) {
//                Text("Solicitar y Mostrar Token FCM")
//            }
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            // Mostrar el estado de carga o el token
//            if (isFetching) {
//                CircularProgressIndicator()
//                Spacer(modifier = Modifier.height(8.dp))
//                Text("Obteniendo token...")
//            } else {
//                // Mostrar el token o el mensaje de estado
//                Text(
//                    text = "Estado del Token:",
//                    style = MaterialTheme.typography.titleMedium
//                )
//                Spacer(modifier = Modifier.height(4.dp))
//                Text(
//                    text = fcmToken ?: "Token no disponible",
//                    style = MaterialTheme.typography.bodyLarge
//                )
//            }
//        }
//    }
//    PrintFirebaseToken()
}
@Composable
fun ClinicalDocumentCard(document: ClinicalDocument) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(document.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Fecha: ${document.date}", style = MaterialTheme.typography.bodyMedium)
            Text("Centro: ${document.center}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(document.summary, style = MaterialTheme.typography.bodySmall)

            if (expanded) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                Spacer(Modifier.height(8.dp))
                Text(document.details, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// Modelo simulado
data class ClinicalDocument(
    val id: Int,
    val title: String,
    val date: String,
    val center: String,
    val summary: String,
    val details: String
)