package io.expert.android_firebase

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val titles = listOf("Notas", "Contactos", "Fotos")
    LaunchedEffect(selectedTab) { AnalyticsManager.logScreenView(titles[selectedTab]) }
    LaunchedEffect(Unit) { RemoteConfigManager.init() }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(titles[selectedTab], style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = {
                FirebaseAuth.getInstance().signOut()
                onLogout()
            }) { Text("Salir") }
        }

        Text(
            RemoteConfigManager.welcomeMessage,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        TextButton(onClick = {
            com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance()
                .recordException(RuntimeException("Error no fatal de prueba"))
        }) { Text("Forzar error (prueba de Crashlytics)") }

        TextButton(onClick = {
            Thread { throw RuntimeException("Cierre de prueba de Crashlytics") }.start()
        }) { Text("Forzar cierre") }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> NotesScreen()
                1 -> ContactsScreen()
                else -> PhotosScreen()
            }
        }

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
}