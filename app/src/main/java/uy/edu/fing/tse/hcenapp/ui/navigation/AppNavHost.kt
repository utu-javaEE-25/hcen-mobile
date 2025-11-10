package uy.edu.fing.tse.hcenapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import uy.edu.fing.tse.hcenapp.ui.home.HomeScreen
import uy.edu.fing.tse.hcenapp.ui.login.LoginScreen
import uy.edu.fing.tse.hcenapp.ui.solicitud.SolicitudScreen
import uy.edu.fing.tse.hcenapp.ui.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val SOLICITUD = "solicitud"
}

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) { SplashScreen(navController) }
        composable(Routes.LOGIN)  { LoginScreen(navController) }
        composable(Routes.HOME)   { HomeScreen() }

        // Destino que responde al deeplink hcen://solicitud
        composable(
            route = Routes.SOLICITUD,
            deepLinks = listOf(
                navDeepLink { uriPattern = "hcen://solicitud" }
            )
        ) { SolicitudScreen() }
    }
}
