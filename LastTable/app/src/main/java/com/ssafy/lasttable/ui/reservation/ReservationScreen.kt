package com.ssafy.lasttable.ui.reservation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.navigation.Routes
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.shoppingcart.ShoppingCartViewModel
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch

@Composable
fun ReservationScreen(navController: NavController, sViewModel: ShoppingCartViewModel) {
    val rViewModel: ReservationViewModel = viewModel()
    val menuList by rViewModel.menuList.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<Menu?>(null) }
    var quantity by remember { mutableStateOf(1) }

    LaunchedEffect(Unit) {
        rViewModel.getMenuList()
    }

    val tabs = listOf("추천", "런치", "디너", "단품")
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var tabRowHeightPx by remember { mutableStateOf(0) }

    // 이미지(0), TabRow(1) 다음부터가 섹션 헤더 (2, 3, 4, 5)
    val headerIndexes = remember { listOf(2, 3, 4, 5) }

    val selectedTabIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo

            if (visibleItems.isEmpty()) return@derivedStateOf 0

            val tabBottom = visibleItems.firstOrNull { it.index == 1 }
                ?.let { it.offset + it.size } ?: 0

            val currentHeader = visibleItems
                .filter { it.index in headerIndexes }
                .lastOrNull { it.offset <= tabBottom + 50 }

            if (currentHeader != null) {
                headerIndexes.indexOf(currentHeader.index)
            } else {
                val isAtBottom = layoutInfo.visibleItemsInfo.lastOrNull()?.index == 5
                if (isAtBottom) 3 else 0
            }
        }
    }

    val aiResponse by rViewModel.aiRecommendation.collectAsState()
    var showRecommendDialog by remember { mutableStateOf(false) }

    var selectedMealTime by remember { mutableStateOf("상관없음") }
    val selectedIngredients = remember { mutableStateListOf<String>() }

    var priceRange by remember { mutableStateOf(50000f..150000f) }

    if (showRecommendDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {
                showRecommendDialog = false
                rViewModel.clearRecommendation()
            }
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "사장님 AI 메뉴 추천",
                        style = TextStyle(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainBrown
                        )
                    )
                    MySpacer(16.dp)

                    SectionTitle("방문 시간", small = true)
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("상관없음", "런치", "디너").forEach { time ->
                            CompactChip(
                                selected = selectedMealTime == time,
                                text = time
                            ) { selectedMealTime = time }
                        }
                    }
                    MySpacer(12.dp)

                    SectionTitle(
                        title = "예산 범위: ${priceRange.start.toInt() / 10000}만 ~ ${priceRange.endInclusive.toInt() / 10000}만",
                        small = true
                    )
                    RangeSlider(
                        value = priceRange,
                        onValueChange = { priceRange = it },
                        valueRange = 50000f..150000f,
                        colors = SliderDefaults.colors(
                            thumbColor = MainBrown,
                            activeTrackColor = MainBrown,
                            inactiveTrackColor = MainBrown.copy(alpha = 0.1f),
                            activeTickColor = Color.Transparent,
                            inactiveTickColor = Color.Transparent
                        ),
                        modifier = Modifier.height(30.dp)
                    )
                    MySpacer(16.dp)

                    SectionTitle("선호 식재료 (중복 선택)", small = true)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val ingredients = listOf("참다랑어", "전복", "장어", "새우", "연어", "광어")
                        ingredients.forEach { item ->
                            SmallIngredientItem(
                                text = item,
                                isSelected = selectedIngredients.contains(item),
                                onCheckedChange = { isChecked ->
                                    if (isChecked) selectedIngredients.add(item) else selectedIngredients.remove(
                                        item
                                    )
                                }
                            )
                        }
                    }
                    MySpacer(12.dp)

                    if (aiResponse.isNotEmpty()) {
                        Surface(
                            color = MainBrown.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MainBrown.copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiResponse,
                                modifier = Modifier.padding(12.dp),
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = Color(0xFF444444)
                                )
                            )
                        }
                        MySpacer(16.dp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showRecommendDialog = false; rViewModel.clearRecommendation()
                            }
                        ) {
                            Text("닫기", fontSize = 13.sp, color = Color.Gray)
                        }
                        Button(
                            modifier = Modifier.weight(1.5f),
                            onClick = {
                                val query =
                                    "시간:$selectedMealTime, 예산:${priceRange.start.toInt()}~${priceRange.endInclusive.toInt()}, 재료:${
                                        selectedIngredients.joinToString(",")
                                    }"
                                rViewModel.askAiRecommendation(query)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MainBrown),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "추천받기",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        state = listState,
    ) {
        item {
            Image(
                painter = painterResource(R.drawable.sample2),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
        }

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
                                    .background(
                                        color = MainBrown,
                                        shape = RoundedCornerShape(4.dp)
                                    ),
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
                                    color = if (selectedTabIndex == index) MainBrown else MainBrown.copy(
                                        alpha = 0.5f
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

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
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MainBrown
                                )
                            )

                            if (title == "추천") {
                                TextButton(
                                    onClick = {
                                        showRecommendDialog = true
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.img_chatbot),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MainBrown
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "사장님께 메뉴 추천받기 >",
                                            style = TextStyle(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MainBrown,
                                                textDecoration = TextDecoration.Underline
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        MySpacer(16.dp)

                        val filteredMenu = menuList.filter { it.category == categories[index] }
                        if (filteredMenu.isEmpty()) {
                            Text("상품 준비 중입니다.", color = Color.Gray, fontSize = 14.sp)
                        } else {
                            filteredMenu.forEach { menu ->
                                MenuItem(
                                    menu = menu,
                                    onItemClick = {
                                        if (menu.category != "SINGLE") {
                                            navController.navigate(Routes.MENU_DETAIL + "/${menu.menuId}")
                                        } else {
                                            // 장바구니에 추가할거냐구 다이얼로그 띄우기
                                            showDialog = true
                                            selectedItem = menu

                                        }
                                    }
                                )
                            }
                        }

                        MySpacer(20.dp)

                    }
                }
            }
        }
    }

    if (showDialog && selectedItem != null) {
        val menu = selectedItem!!

        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Color.White,
            confirmButton = {

                // 버튼 영역
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = {
                            quantity = 1
                            showDialog = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MainBrown),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MainBrown
                        )
                    ) {
                        Text("취소")
                    }

                    Button(
                        onClick = {
                            sViewModel.addItem(menu, quantity)
                            quantity = 1
                            showDialog = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MainBrown,
                            contentColor = Color.White
                        )
                    ) {
                        Text("담기")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 메뉴명
                    Text(
                        text = menu.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    MySpacer(10.dp)

                    AsyncImage(
                        model = "${ApplicationClass.MENU_IMG_URL}${menu.img}",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        placeholder = painterResource(R.drawable.sample2),
                        error = painterResource(R.drawable.sample2)
                    )

                    Text(
                        text = "${menu.price}원",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MainBrown
                            ),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_minus),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Text(
                            text = quantity.toString(),
                            modifier = Modifier.padding(horizontal = 20.dp),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = { if (quantity < 10) quantity++ },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MainBrown
                            ),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // 총 금액
                    Text(
                        text = "총 ${menu.price * quantity}원",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainBrown
                    )
                }
            }
        )
    }
}

@Composable
fun SectionTitle(title: String, small: Boolean = false) {
    Text(
        text = title,
        style = TextStyle(
            fontSize = if (small) 12.sp else 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MainBrown.copy(alpha = 0.7f)
        )
    )
}

@Composable
fun CompactChip(selected: Boolean, text: String, onClick: () -> Unit) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text, fontSize = 11.sp) },
        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
            selectedContainerColor = MainBrown,
            selectedLabelColor = Color.White
        ),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.height(28.dp)
    )
}

@Composable
fun SmallIngredientItem(text: String, isSelected: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        onClick = { onCheckedChange(!isSelected) },
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MainBrown else Color(0xFFF5F5F5),
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = if (isSelected) Color.White else Color.Gray
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.White else Color(0xFF666666)
            )
        }
    }
}
