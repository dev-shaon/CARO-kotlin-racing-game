package com.caro.racing.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.caro.racing.ui.screens.GarageScreen
import com.caro.racing.ui.screens.LevelSelectScreen
import com.caro.racing.ui.screens.MapSelectScreen
import com.caro.racing.ui.screens.MenuScreen
import com.caro.racing.ui.screens.RaceScreen
import com.caro.racing.ui.screens.SplashScreen

@Composable
fun CaroNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "splash") {
        composable("splash") {
            SplashScreen { nav.navigate("menu") { popUpTo("splash") { inclusive = true } } }
        }
        composable("menu") {
            MenuScreen(onPlay = { nav.navigate("maps") }, onGarage = { nav.navigate("garage") })
        }
        composable("maps") {
            MapSelectScreen(onBack = { nav.popBackStack() }, onMap = { nav.navigate("levels/$it") })
        }
        composable("levels/{mapId}", arguments = listOf(navArgument("mapId") { type = NavType.IntType })) { entry ->
            LevelSelectScreen(
                mapId = entry.arguments?.getInt("mapId") ?: 0,
                onBack = { nav.popBackStack() },
                onGarage = { nav.navigate("garage") },
                onLevel = { nav.navigate("race/$it") }
            )
        }
        composable("garage") { GarageScreen(onBack = { nav.popBackStack() }) }
        composable("race/{levelId}", arguments = listOf(navArgument("levelId") { type = NavType.IntType })) { entry ->
            RaceScreen(
                levelId = entry.arguments?.getInt("levelId") ?: 1,
                onExit = { nav.popBackStack() },
                onNext = { id ->
                    nav.navigate("race/$id") { popUpTo("race/{levelId}") { inclusive = true } }
                }
            )
        }
    }
}
