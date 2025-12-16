package com.example.scratchcard.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.scratchcard.home.homeScreen
import com.example.scratchcard.scratch.ScratchCardScreen

@Composable
fun AppNavGraph(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = Routes.SCRATCH
    ) {
        composable(Routes.SCRATCH) {
            ScratchCardScreen(navController)
        }

        composable(Routes.HOME) {
            homeScreen()
        }
    }
}
