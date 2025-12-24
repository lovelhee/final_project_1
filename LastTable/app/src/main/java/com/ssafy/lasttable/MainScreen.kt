package com.ssafy.lasttable

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.ssafy.lasttable.ui.notification.NotificationScreen
import com.ssafy.lasttable.ui.reservation.MenuDetailScreen
import com.ssafy.lasttable.ui.reservation.ReservationScreen
import com.ssafy.lasttable.ui.shoppingcart.ShoppingCartScreen
import com.ssafy.lasttable.ui.shoppingcart.ShoppingCartViewModel
import com.ssafy.lasttable.ui.theme.MainBrown

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(showNfcDialog: MutableState<Boolean>) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val shoppingCartViewModel = remember {
        ShoppingCartViewModel(context)
    }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val isKeyboardVisible = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp

    Scaffold(
        topBar = { TopBar(navController, shoppingCartViewModel) },
        bottomBar = {
            val shouldShowBottomBar =
                !currentRoute.orEmpty().startsWith(Routes.MENU_DETAIL) &&
                        !(currentRoute == Routes.CHATBOT && isKeyboardVisible) &&
                        !(currentRoute == Routes.SHOPPING_CART)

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
            shoppingCartViewModel = shoppingCartViewModel,
            modifier = Modifier.padding(adjustedPadding)
        )

        if (showNfcDialog.value) {
            AlertDialog(
                onDismissRequest = { showNfcDialog.value = false },
                confirmButton = {
                    Button(
                        onClick = { showNfcDialog.value = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MainBrown)
                    ) {
                        Text("확인")
                    }
                },
                title = {
                    Text(
                        text = "매장 도착 확인",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                },
                text = {
                    Text(text = "LastTable NFC가 인식되었습니다.\n매장에 도착하신 것을 환영합니다!")
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavHost(
    navController: NavHostController,
    shoppingCartViewModel: ShoppingCartViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier.background(Color.White)
    ) {
        composable(Routes.HOME) { HomeScreen(navController) }

        // shoppingCartViewModel을 파라미터로 전달
        composable(Routes.RESERVATION) {
            ReservationScreen(navController, shoppingCartViewModel)
        }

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

        composable(Routes.NOTIFICATION) { NotificationScreen() }

        // 같은 viewModel 인스턴스 전달
        composable(Routes.SHOPPING_CART) {
            ShoppingCartScreen(shoppingCartViewModel)
        }
    }
}