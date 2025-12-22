package com.ssafy.lasttable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ssafy.lasttable.navigation.BottomNavigationBar
import com.ssafy.lasttable.navigation.Routes
import com.ssafy.lasttable.ui.chatbot.ChatbotScreen
import com.ssafy.lasttable.ui.components.TopBar
import com.ssafy.lasttable.ui.home.HomeScreen
import com.ssafy.lasttable.ui.lasttable.LastTableScreen
import com.ssafy.lasttable.ui.my.MyScreen
import com.ssafy.lasttable.ui.reservation.MenuDetailScreen
import com.ssafy.lasttable.ui.reservation.ReservationScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    val hideBottomNavRoutes = listOf(
        Routes.MENU_DETAIL,
    )

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        topBar = {
            TopBar(navController)
        },
        bottomBar = {
            if (currentRoute !in hideBottomNavRoutes) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        AppNavHost(navController = navController, modifier = Modifier.padding(innerPadding))
    }
}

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
        composable(Routes.RESERVATION) { ReservationScreen(navController) }
        composable(Routes.MENU_DETAIL) { MenuDetailScreen() }
        composable(Routes.LAST_TABLE) { LastTableScreen() }
        composable(Routes.CHATBOT) { ChatbotScreen() }
        composable(Routes.MY) { MyScreen() }
    }
}