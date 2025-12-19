package com.ssafy.lasttable.core.navigation

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import com.ssafy.lasttable.R

data class BottomNavItem(
    val route: String,
    val label: String,
    val iconRes: Int,  // painterResource()에서 사용할 리소스 ID만 저장
    val isCenter: Boolean = false
)

// 아이콘을 "리소스 ID"로만 저장합니다
val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "홈", R.drawable.ic_home),
    BottomNavItem(Routes.RESERVATION, "예약", R.drawable.ic_reservation),
    BottomNavItem(Routes.LASTTABLE, "LastTable", R.drawable.ic_lasttable, isCenter = true),
    BottomNavItem(Routes.CHATBOT, "챗봇", R.drawable.ic_chatbot),
    BottomNavItem(Routes.MY, "MY", R.drawable.ic_mypage)
)

@Composable
fun GetBottomNavItems(): List<BottomNavItemWithIcon> {
    return bottomNavItems.map {
        BottomNavItemWithIcon(
            route = it.route,
            label = it.label,
            icon = painterResource(id = it.iconRes),  // Composable에서 painterResource() 호출
            isCenter = it.isCenter
        )
    }
}

// painterResource를 적용한 BottomNavItem
data class BottomNavItemWithIcon(
    val route: String,
    val label: String,
    val icon: Painter,
    val isCenter: Boolean = false
)
