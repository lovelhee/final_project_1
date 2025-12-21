package com.ssafy.lasttable.core.navigation

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ssafy.lasttable.feature.chatbot.ChatbotScreen
import com.ssafy.lasttable.feature.home.HomeScreen
import com.ssafy.lasttable.feature.lasttable.LastTableScreen
import com.ssafy.lasttable.feature.my.MyScreen
import com.ssafy.lasttable.feature.reservation.ReservationScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier.background(Color.White)
    ) {
        composable(Routes.HOME) { HomeScreen() }
        composable(Routes.RESERVATION) { ReservationScreen() }
        composable(Routes.LASTTABLE) { LastTableScreen() }
        composable(Routes.CHATBOT) { ChatbotScreen() }
        composable(Routes.MY) { MyScreen() }
    }
}