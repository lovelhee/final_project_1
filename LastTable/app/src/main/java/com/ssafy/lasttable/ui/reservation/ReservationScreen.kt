package com.ssafy.lasttable.ui.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ssafy.lasttable.R
import com.ssafy.lasttable.navigation.Routes
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch
@Composable
fun ReservationScreen(navController: NavController) {
    val viewModel: ReservationViewModel = viewModel()
    val menuList by viewModel.menuList.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getMenuList()
    }

    val tabs = listOf("추천", "런치", "디너", "단품")
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var tabRowHeightPx by remember { mutableStateOf(0) }

    // 이미지(0), TabRow(1) 다음부터가 섹션 헤더입니다. (2, 3, 4, 5)
    val headerIndexes = remember { listOf(2, 3, 4, 5) }

    // 개선된 탭 인덱스 계산 로직
    val selectedTabIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo

            if (visibleItems.isEmpty()) return@derivedStateOf 0

            // 탭 바의 하단 위치를 기준으로 계산
            val tabBottom = visibleItems.firstOrNull { it.index == 1 }
                ?.let { it.offset + it.size } ?: 0

            // 현재 화면에 보이는 헤더들 중에서 탭바 아래에 있는 것들을 찾음
            val currentHeader = visibleItems
                .filter { it.index in headerIndexes }
                .lastOrNull { it.offset <= tabBottom + 50 } // 약간의 오차 범위를 줌

            if (currentHeader != null) {
                headerIndexes.indexOf(currentHeader.index)
            } else {
                // 만약 스크롤이 끝까지 내려가서 "단품"이 충분히 위로 못 올라올 경우를 대비
                val isAtBottom = layoutInfo.visibleItemsInfo.lastOrNull()?.index == 5
                if (isAtBottom) 3 else 0
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        state = listState,
    ) {
        // 0번 인덱스: 상단 이미지
        item {
            Image(
                painter = painterResource(R.drawable.sample2),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(250.dp) // 예시 높이
            )
        }

        // 1번 인덱스: 스티키 탭 바
        stickyHeader {
            Surface(
                modifier = Modifier.onSizeChanged { tabRowHeightPx = it.height },
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                TabRow(
                    containerColor = Color.White,
                    selectedTabIndex = selectedTabIndex,
                    divider = {},
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.Indicator(
                                modifier = Modifier
                                    .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                    .height(3.dp)
                                    .padding(horizontal = 16.dp)
                                    .background(color = MainBrown, shape = RoundedCornerShape(4.dp)),
                                color = Color.Transparent
                            )
                        }
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = {
                                scope.launch {
                                    // 탭 클릭 시 해당 헤더로 스크롤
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
                                    color = if (selectedTabIndex == index) MainBrown else MainBrown.copy(alpha = 0.5f)
                                )
                            }
                        )
                    }
                }
            }
        }

        // 2, 3, 4, 5번 인덱스: 각 카테고리 섹션
        if (menuList.isEmpty()) {
            item {
                Text("아직 오픈 전이에요!", modifier = Modifier.padding(16.dp))
            }
        } else {
            val categories = listOf("RECOMMENDED", "LUNCH", "DINNER", "SINGLE")

            tabs.forEachIndexed { index, title ->
                item(key = title) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .heightIn(min = 400.dp) // 단품 항목이 적어도 탭 전환이 잘 되도록 최소 높이 설정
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

                        val filteredMenu = menuList.filter { it.category == categories[index] }
                        if (filteredMenu.isEmpty()) {
                            Text("상품 준비 중입니다.", color = Color.Gray, fontSize = 14.sp)
                        } else {
                            filteredMenu.forEach { menu ->
                                MenuItem(
                                    menu = menu,
                                    onItemClick = { navController.navigate(Routes.MENU_DETAIL + "/${menu.menuId}") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}




