package com.ssafy.lasttable

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ssafy.lasttable.navigation.BottomNavigationBar
import com.ssafy.lasttable.navigation.Routes
import com.ssafy.lasttable.ui.chatbot.ChatbotScreen
import com.ssafy.lasttable.ui.components.TopBar
import com.ssafy.lasttable.ui.home.HomeScreen
import com.ssafy.lasttable.ui.lasttable.LastTableScreen
import com.ssafy.lasttable.ui.my.MyScreen
import com.ssafy.lasttable.ui.reservation.MenuDetailScreen
import com.ssafy.lasttable.ui.reservation.ReservationScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    val isKeyboardVisible = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp

    Scaffold(
        topBar = { TopBar(navController) },
        bottomBar = {
            val shouldShowBottomBar =
                !currentRoute.orEmpty().startsWith(Routes.MENU_DETAIL) &&
                        !(currentRoute == Routes.CHATBOT && isKeyboardVisible)


            if (shouldShowBottomBar) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        val adjustedPadding = if (currentRoute == Routes.CHATBOT) {
            PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = if (isKeyboardVisible) 0.dp else innerPadding.calculateBottomPadding()
            )
        } else {
            innerPadding
        }

        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(adjustedPadding)
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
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
        composable(Routes.HOME) { HomeScreen(navController) }

        composable(Routes.RESERVATION) { ReservationScreen(navController) }

        composable(
            route = Routes.MENU_DETAIL + "/{menuId}",
            arguments = listOf(navArgument("menuId") {
                type = NavType.LongType
            })
        ) { backStackEntry ->
            val menuId = backStackEntry.arguments?.getLong("menuId")
            if (menuId != null) {
                MenuDetailScreen(navController = navController, menuId = menuId)
            }
        }

        composable(Routes.LAST_TABLE) {
            LastTableScreen(reservationId = null)
        }

        // reservationId를 받는 Route
        composable(
            route = Routes.LAST_TABLE_WITH_ID,
            arguments = listOf(navArgument("reservationId") {
                type = NavType.LongType
            })
        ) { backStackEntry ->
            val reservationId = backStackEntry.arguments?.getLong("reservationId")
            LastTableScreen(reservationId = reservationId)
        }

        composable(Routes.CHATBOT) { ChatbotScreen(navController) }

        composable(Routes.MY) { MyScreen(navController) }
    }
}