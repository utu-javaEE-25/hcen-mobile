package uy.edu.fing.tse.hcenapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import uy.edu.fing.tse.hcenapp.ui.home.HomeScreen
import uy.edu.fing.tse.hcenapp.ui.login.LoginScreen
import uy.edu.fing.tse.hcenapp.ui.splash.SplashScreen
import uy.edu.fing.tse.hcenapp.ui.login.LoginViewModel
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
}
@Composable
fun AppNavHost(navController: NavHostController, loginViewModel: LoginViewModel) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) { SplashScreen(navController) }
        composable(Routes.LOGIN) { LoginScreen(navController, loginViewModel) }
        composable(Routes.HOME) { HomeScreen() }
    }
}