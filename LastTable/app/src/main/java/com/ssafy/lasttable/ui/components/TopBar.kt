package com.ssafy.lasttable.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ssafy.lasttable.R
import com.ssafy.lasttable.navigation.Routes
import com.ssafy.lasttable.navigation.bottomNavItems
import com.ssafy.lasttable.ui.shoppingcart.ShoppingCartViewModel
import com.ssafy.lasttable.ui.theme.MainBrown


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(navController: NavController, sViewModel: ShoppingCartViewModel) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val cartItems by sViewModel.cartItems.collectAsState()

    val canNavigateBack = remember(currentRoute) {
        val isBottomRoute = bottomNavItems.any { it.route == currentRoute }
        !isBottomRoute && navController.previousBackStackEntry != null
    }

    val showShoppingCart = remember(currentRoute) {
        currentRoute == Routes.RESERVATION || currentRoute?.startsWith(Routes.MENU_DETAIL) == true
    }

    val isShoppingCart = remember(currentRoute) {
        currentRoute == Routes.SHOPPING_CART
    }

    CenterAlignedTopAppBar(
        title = {
            Icon(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "App Logo",
                modifier = Modifier.size(120.dp),
                tint = Color.Unspecified
            )
        },
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        modifier = Modifier.size(32.dp),
                        tint = MainBrown

                    )
                }
            }
        },
        actions = {
            Row {
                if (!isShoppingCart) {
                    if (!showShoppingCart) {
                        IconButton(onClick = {
                            navController.navigate(Routes.NOTIFICATION)
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_notification),
                                contentDescription = "Notifications",
                                modifier = Modifier.size(20.dp),
                                tint = Color.Unspecified
                            )
                        }
                    }
                }

                if (showShoppingCart) {
                    Box {
                        IconButton(onClick = {
                            navController.navigate(Routes.SHOPPING_CART)
                        }) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = "Shopping Cart",
                                modifier = Modifier.size(24.dp),
                                tint = MainBrown
                            )
                        }

                        // 장바구니 개수 배지
                        if (cartItems.isNotEmpty()) {
                            Badge(
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = cartItems.size.toString(),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        },

        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.White
        ),
    )
}