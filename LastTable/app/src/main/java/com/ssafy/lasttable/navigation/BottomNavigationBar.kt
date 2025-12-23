package com.ssafy.lasttable.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ssafy.lasttable.ui.theme.DarkGray
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun BottomNavigationBar(navController: NavController) {
    val bottomNavItemsWithIcon = getBottomNavItems()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Box(
        modifier = Modifier
            .background(Color.White)
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            color = Color.White,
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomNavItemsWithIcon.forEachIndexed { index, item ->
                    // 중앙 아이템 위치에서 Spacer로 공간 비우기
                    if (item.isCenter) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val isSelected = currentRoute == item.route

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    if (!isSelected) {
                                        navController.navigate(item.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp),
                                colorFilter = ColorFilter.tint(
                                    if (isSelected) MainBrown else DarkGray
                                )
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MainBrown else DarkGray
                            )
                        }
                    }
                }
            }
        }

        val centerItem = bottomNavItemsWithIcon.first { it.isCenter }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp),      // 위로 솟아오르게 조절
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FloatingActionButton(
                onClick = {
                    navController.navigate(centerItem.route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.size(60.dp),
                containerColor = MainBrown,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Image(
                    painter = centerItem.icon,
                    contentDescription = centerItem.label,
                    modifier = Modifier.size(28.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }

            Spacer(modifier = Modifier.height(6.dp)) // 버튼과 글자 사이 간격
            Text(
                text = centerItem.label, // "LastTable"
                style = MaterialTheme.typography.labelSmall,
                color = MainBrown
            )
        }
    }
}