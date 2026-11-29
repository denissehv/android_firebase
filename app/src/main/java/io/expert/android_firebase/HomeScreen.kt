package io.expert.android_firebase

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }
    val titles = listOf("Notas", "Contactos", "Fotos")

    // Texto que se muestra bajo el saludo: nombre, correo o invitado
    val user = FirebaseAuth.getInstance().currentUser
    val userLabel = when {
        user == null -> "Usuario"
        user.isAnonymous -> "Invitado"
        else -> user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.takeIf { it.isNotBlank() }
            ?: "Usuario"
    }

    LaunchedEffect(selectedTab) { AnalyticsManager.logScreenView(titles[selectedTab]) }
    LaunchedEffect(Unit) { RemoteConfigManager.init() }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = RemoteConfigManager.welcomeMessage,
                            fontSize = 20.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userLabel,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDialog = true }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Create, contentDescription = "Notas") },
                    label = { Text("Notas") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Contactos") },
                    label = { Text("Contactos") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.AccountBox, contentDescription = "Fotos") },
                    label = { Text("Fotos") }
                )
            }
        }
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding)) {
            // Botones de prueba de Crashlytics: bórralos cuando termines de probar
            Row {
                TextButton(onClick = {
                    FirebaseCrashlytics.getInstance()
                        .recordException(RuntimeException("Error no fatal de prueba"))
                }) { Text("Forzar error") }
                TextButton(onClick = {
                    Thread { throw RuntimeException("Cierre de prueba de Crashlytics") }.start()
                }) { Text("Forzar cierre") }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> NotesScreen()
                    1 -> ContactsScreen()
                    else -> PhotosScreen()
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Estás seguro que deseas cerrar sesión?") },
            confirmButton = {
                Button(onClick = {
                    showDialog = false
                    AnalyticsManager.logButtonClick("cerrar_sesion")
                    FirebaseAuth.getInstance().signOut()
                    onLogout()
                }) { Text("Aceptar") }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) { Text("Cancelar") }
            }
        )
    }
}