package io.expert.android_firebase

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val start = if (FirebaseAuth.getInstance().currentUser == null)
        Routes.Login.route else Routes.Home.route

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.Login.route) { LoginScreen(navController) }
        composable(Routes.SignUp.route) { SignUpScreen(navController) }
        composable(Routes.ForgotPassword.route) { ForgotPasswordScreen(navController) }
        composable(Routes.Home.route) {
            NotesScreen(onLogout = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(Routes.Home.route) { inclusive = true }
                }
            })
        }
    }
}