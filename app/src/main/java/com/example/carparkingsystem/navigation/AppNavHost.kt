package com.example.carparkingsystem.navigation

import android.R.attr.type
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carparkingsystem.ui.theme.screens.car.AddCarScreen
import com.example.carparkingsystem.ui.theme.screens.car.CarListScreen
import com.example.carparkingsystem.ui.theme.screens.car.UpdateCarScreen
import com.example.carparkingsystem.ui.theme.screens.dashboard.Dashboard
import com.example.carparkingsystem.ui.theme.screens.login.LoginScreen
import com.example.carparkingsystem.ui.theme.screens.register.RegisterScreen


@Composable
fun AppNavHost(navController: NavHostController = rememberNavController(),
               startDestination: String = ROUTE_CAR){
    NavHost(navController = navController,
        startDestination = startDestination,){
        composable(ROUTE_CAR) { AddCarScreen(navController) }
        composable(ROUTE_REGISTER){ RegisterScreen(navController) }
        composable(ROUTE_LOGIN){ LoginScreen(navController) }
        composable(ROUTE_DASHBOARD){ Dashboard(navController) }
        composable(ROUTE_VIEW_CARS){ CarListScreen(navController) }
        composable(ROUTE_UPDATE_CAR,
            arguments = listOf(
                navArgument("carId")
                {type = NavType.StringType})) {
                    backStackEntry ->
            val carId = backStackEntry.arguments?.getString("carId")!!
            UpdateCarScreen(navController,carId)
        }


    }
}
