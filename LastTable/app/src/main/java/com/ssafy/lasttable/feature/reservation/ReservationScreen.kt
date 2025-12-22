package com.ssafy.lasttable.feature.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ssafy.lasttable.R
import com.ssafy.lasttable.core.component.MySpacer
import com.ssafy.lasttable.core.navigation.Routes
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch

@Composable
fun ReservationScreen(navController: NavController) {
    val tabs = listOf("추천", "런치", "디너", "단품")

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var tabRowHeightPx by remember { mutableStateOf(0) }

    // 0: 이미지
    // 1: TabRow
    // 2,3,4,5: 섹션 헤더
    val headerIndexes = listOf(2, 3, 4, 5)

    val selectedTabIndex by remember {
        derivedStateOf {
            val tabBottom = listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == 1 }
                ?.let { it.offset + it.size }
                ?: 0

            val currentHeader = listState.layoutInfo.visibleItemsInfo
                .filter { it.index in headerIndexes }
                .lastOrNull { it.offset <= tabBottom }

            headerIndexes.indexOf(currentHeader?.index).coerceAtLeast(0)
        }
    }

    LazyColumn(
        state = listState,
    ) {
        item {
            Image(
                painter = painterResource(R.drawable.sample2),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
            )
        }

        stickyHeader {
            Surface(
                modifier = Modifier.onSizeChanged {
                    tabRowHeightPx = it.height
                },
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                TabRow(
                    containerColor = Color.White,
                    selectedTabIndex = selectedTabIndex,
                    divider = {},
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                .height(3.dp)
                                .padding(horizontal = 16.dp)
                                .background(
                                    color = MainBrown,
                                    shape = RoundedCornerShape(4.dp)
                                ),
                            color = Color.Transparent
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = {
                                scope.launch {
                                    listState.animateScrollToItem(
                                        index = headerIndexes[index],
                                        scrollOffset = -tabRowHeightPx
                                    )
                                }
                            },
                            text = {
                                Text(
                                    title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedTabIndex == index)
                                        MainBrown else MainBrown.copy(alpha = 0.5f)
                                )
                            }
                        )
                    }
                }
            }
        }

        tabs.forEach { title ->
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 16.dp)
                ) {
                    Text(
                        text = title,
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainBrown
                        )
                    )

                    MySpacer(16.dp)

                    // TODO: 이부분도 메뉴 리스트 개수로 foreach 돌릴 예정...
                    // 나중에 메뉴 담아서 넘기기
                    MenuItem(onItemClick = { navController.navigate(Routes.MENU_DETAIL)})
                    MenuItem(onItemClick = { navController.navigate(Routes.MENU_DETAIL)})
                    MenuItem(onItemClick = { navController.navigate(Routes.MENU_DETAIL)})
                }
            }
        }
    }
}

