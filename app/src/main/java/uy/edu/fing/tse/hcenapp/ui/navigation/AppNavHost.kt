package uy.edu.fing.tse.hcenapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import androidx.navigation.navDeepLink
import uy.edu.fing.tse.hcenapp.ui.home.HomeScreen
import uy.edu.fing.tse.hcenapp.ui.login.LoginScreen
import uy.edu.fing.tse.hcenapp.ui.solicitud.SolicitudScreen
import uy.edu.fing.tse.hcenapp.ui.splash.SplashScreen
import uy.edu.fing.tse.hcenapp.ui.document.DocumentScreen
import uy.edu.fing.tse.hcenapp.ui.history.AccessHistoryScreen
import uy.edu.fing.tse.hcenapp.ui.policy.PolicyScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val SOLICITUD = "solicitud"
    const val DOCUMENT = "document/{docId}"
    const val HISTORY = "history"
    const val POLICY = "policy"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = Routes.SPLASH
) {
    NavHost(navController = navController, startDestination = startDestination) {

        // Pantalla de Splash
        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }

        // Login OIDC (gub.uy)
        composable(Routes.LOGIN) {
            LoginScreen(navController)
        }

        // Home principal — incluye accesos a historial, documento demo y políticas
        composable(Routes.HOME) {
            HomeScreen(
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenDocDemo = { navController.navigate("document/123") },
                onOpenPolicies = { navController.navigate(Routes.POLICY) }
            )
        }

        // Historial de accesos del usuario
        composable(Routes.HISTORY) {
            AccessHistoryScreen()
        }

        // Solicitudes (con soporte de deep link)
        composable(
            route = Routes.SOLICITUD,
            deepLinks = listOf(
                navDeepLink { uriPattern = "hcen://solicitud" }
            )
        ) {
            SolicitudScreen()
        }

        // Visor de documento de HCE (PDF)
        // Soporta deep link: hcen://document/{docId}
        composable(
            route = Routes.DOCUMENT,
            arguments = listOf(
                navArgument("docId") { type = NavType.StringType }
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "hcen://document/{docId}" }
            )
        ) { backStackEntry ->
            val docId = backStackEntry.arguments?.getString("docId") ?: return@composable
            DocumentScreen(docId = docId)
        }

        // Gestión de políticas de acceso a la HCE (con deep link)
        composable(
            route = Routes.POLICY,
            deepLinks = listOf(
                navDeepLink { uriPattern = "hcen://policy" }
            )
        ) {
            PolicyScreen()
        }
    }
}
