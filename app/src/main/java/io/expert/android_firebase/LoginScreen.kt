package io.expert.android_firebase

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { AnalyticsManager.logScreenView("Login") }

    fun goHome(method: String) {
        AnalyticsManager.logLogin(method)
        navController.navigate(Routes.Home.route) {
            popUpTo(Routes.Login.route) { inclusive = true }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Mis notas", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    message = "Escribe tu correo y contraseña"
                } else {
                    auth.signInWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener { goHome("email") }
                        .addOnFailureListener { message = it.message ?: "Error al iniciar sesión" }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Iniciar sesión") }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                scope.launch {
                    try {
                        val idToken = GoogleSignInHelper.getIdToken(context)
                        val credential = GoogleAuthProvider.getCredential(idToken, null)
                        auth.signInWithCredential(credential)
                            .addOnSuccessListener { goHome("google") }
                            .addOnFailureListener {
                                message = it.message ?: "Error con Google"
                            }
                    } catch (e: Exception) {
                        message = e.message ?: "No se pudo iniciar sesión con Google"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Continuar con Google") }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                auth.signInAnonymously()
                    .addOnSuccessListener { goHome("anonymous") }
                    .addOnFailureListener { message = it.message ?: "Error al entrar como invitado" }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Entrar como invitado") }

        TextButton(onClick = { navController.navigate(Routes.ForgotPassword.route) }) {
            Text("¿Olvidaste tu contraseña?")
        }
        TextButton(onClick = { navController.navigate(Routes.SignUp.route) }) {
            Text("¿No tienes cuenta? Regístrate")
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(message, color = MaterialTheme.colorScheme.error)
        }
    }
}