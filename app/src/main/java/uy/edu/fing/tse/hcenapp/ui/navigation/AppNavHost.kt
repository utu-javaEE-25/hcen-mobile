package uy.edu.fing.tse.hcenapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import androidx.navigation.navDeepLink
import uy.edu.fing.tse.hcenapp.ui.home.HomeScreen
import uy.edu.fing.tse.hcenapp.ui.auth.LoginScreen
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

        // 1) Splash decide si hay sesión válida
        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }

        // 2) Login OIDC → Solo dispara startAuthorization()
        //    NO navega directo al Home (eso lo maneja Splash + AuthRedirectActivity)
        composable(Routes.LOGIN) {
            LoginScreen()
        }

        // 3) Home principal
        composable(Routes.HOME) {
            HomeScreen(
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenDocDemo = { navController.navigate("document/123") },
                onOpenPolicies = { navController.navigate(Routes.POLICY) }
            )
        }

        // 4) Historial de accesos
        composable(Routes.HISTORY) {
            AccessHistoryScreen()
        }

        // 5) Solicitud (deep link hcen://solicitud)
        composable(
            route = Routes.SOLICITUD,
            deepLinks = listOf(
                navDeepLink { uriPattern = "hcen://solicitud" }
            )
        ) {
            SolicitudScreen()
        }

        // 6) Documento PDF (deep link hcen://document/{docId})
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

        // 7) Políticas (deep link hcen://policy)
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
