package io.expert.android_firebase

sealed class Routes(val route: String) {
    object Login : Routes("login")
    object SignUp : Routes("signup")
    object ForgotPassword : Routes("forgot")
    object Home : Routes("home")
}