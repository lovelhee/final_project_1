package com.ssafy.lasttable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.ColorFilter  // ColorFilter 임포트 추가
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ssafy.lasttable.core.navigation.AppNavHost
import com.ssafy.lasttable.core.navigation.GetBottomNavItems
import com.ssafy.lasttable.core.navigation.Routes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController)
        }
    ) { innerPadding ->
        AppNavHost(navController = navController, modifier = Modifier.padding(innerPadding))
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val bottomNavItemsWithIcon = GetBottomNavItems()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Box {
        // 바텀 네비게이션 배경을 하얀색으로 설정
        NavigationBar(
            containerColor = Color.White // 배경색 하얀색
        ) {
            bottomNavItemsWithIcon.forEach { item ->
                val isSelected = currentRoute == item.route

                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        // 선택된 아이템 클릭 시 다른 버튼 활성화
                        if (isSelected) return@NavigationBarItem // 이미 선택된 버튼은 클릭되지 않도록
                        navController.navigate(item.route) {
                            // 각 화면을 popUpTo로 초기화하지 않도록
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Image(
                            painter = item.icon,
                            contentDescription = item.label,
                            colorFilter = ColorFilter.tint(if (isSelected) Color(0xFF624234) else Color(0xFF484C52)) // 아이콘 색상 변경
                        )
                    },
                    label = {
                        Text(
                            item.label,
                            color = if (isSelected) Color(0xFF624234) else Color(0xFF484C52) // 텍스트 색상 변경
                        )
                    }
                )
            }
        }

        // 가운데 아이템(LastTable) 원형으로 설정
        val centerItem = bottomNavItemsWithIcon.first { it.isCenter }

        FloatingActionButton(
            onClick = {
                navController.navigate(centerItem.route) {
                    // FloatingActionButton 클릭 시 다른 아이템이 눌리지 않도록
                    launchSingleTop = true
                    restoreState = true
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp),
            containerColor = Color(0xFF624234), // 가운데 버튼 색상 (고정)
            shape = CircleShape // 원형으로 설정
        ) {
            Image(
                painter = centerItem.icon,
                contentDescription = centerItem.label,
                colorFilter = ColorFilter.tint(Color.White) // 가운데 아이콘 색상은 흰색
            )
        }
    }
}
