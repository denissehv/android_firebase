package io.expert.android_firebase

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ForgotPasswordScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { AnalyticsManager.logScreenView("ForgotPassword") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (email.isBlank()) {
                    isError = true
                    message = "Escribe tu correo"
                } else {
                    auth.sendPasswordResetEmail(email.trim())
                        .addOnSuccessListener {
                            AnalyticsManager.logButtonClick("recuperar_contrasena")
                            isError = false
                            message = "Te enviamos un correo para restablecer tu contraseña"
                        }
                        .addOnFailureListener {
                            isError = true
                            message = it.message ?: "Error al enviar el correo"
                        }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Enviar correo") }

        TextButton(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                color = if (isError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
        }
    }
}