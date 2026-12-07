package dev.hostapp.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.hostapp.mobile.feature.auth.ui.login.LoginRoute
import dev.hostapp.mobile.feature.auth.ui.register.RegisterRoute
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailRoute

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val VERIFY_EMAIL = "verify-email"
}

/** Граф до входа: вход, регистрация, подтверждение email. Пароль между экранами не передаётся (см. PendingSignup). */
@Composable
fun AuthNavHost(sessionExpired: Boolean, onExpiredShown: () -> Unit) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginRoute(
                sessionExpired = sessionExpired,
                onExpiredShown = onExpiredShown,
                onOpenRegister = { navController.navigate(Routes.REGISTER) },
                onOpenVerifyEmail = { navController.navigate(Routes.VERIFY_EMAIL) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterRoute(
                onOpenLogin = { navController.popBackStack(Routes.LOGIN, inclusive = false) },
                onOpenVerifyEmail = { navController.navigate(Routes.VERIFY_EMAIL) },
            )
        }
        composable(Routes.VERIFY_EMAIL) {
            VerifyEmailRoute(
                onBackToLogin = { navController.popBackStack(Routes.LOGIN, inclusive = false) },
            )
        }
    }
}
