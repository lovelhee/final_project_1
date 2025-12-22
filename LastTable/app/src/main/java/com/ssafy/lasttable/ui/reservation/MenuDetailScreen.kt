package com.ssafy.lasttable.ui.reservation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.ui.components.CountChip
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.components.ReserveBottomBar
import com.ssafy.lasttable.ui.components.TimeChip
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDetailScreen(menuId: Long) {
    val viewModel: ReservationViewModel = viewModel()
    val menu by viewModel.menu.collectAsState()

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val scope = rememberCoroutineScope()

    LaunchedEffect(menuId) {
        viewModel.getMenu(menuId)
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = {
            scope.launch { sheetState.hide() }
        },
        containerColor = Color.White,
        dragHandle = {

        },
    ) {
        ReservationDrawerContent(
            onReserveClick = {},
            onDismiss = {}
        )
    }


    Scaffold(
        modifier = Modifier.background(Color.White),
        bottomBar = { ReserveBottomBar() },

        ) {
        LazyColumn(
            modifier = Modifier
                .background(Color.White)
                .padding(it)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                MySpacer(30.dp)
                Text(
                    text = menu.name,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainBrown
                    )
                )
            }

            item {
                Text(
                    text = menu.longDescription,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MainBrown.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.width(300.dp),
                )
            }

            item {
                MySpacer(20.dp)

                AsyncImage(
                    model = "${ApplicationClass.MENU_IMG_URL}${menu.img}",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.0f),
                    placeholder = painterResource(R.drawable.sample2),
                    error = painterResource(R.drawable.sample2)
                )

            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text(
                        text = "이 코스를 할인된 가격으로 예약할 수 있어요",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MainBrown
                        ),
                        modifier = Modifier.padding(vertical = 18.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        LastTableItem({})
                        LastTableItem({})
                    }

                }
            }

        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReservationDrawerContent(
    onReserveClick: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedTime by remember { mutableStateOf<String?>(null) }
    var selectedCount by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 15.dp)
    ) {

        CalendarSection(
            selectedDate = selectedDate,
            onDateSelected = { selectedDate = it }
        )

        MySpacer(20.dp)

        CountSection(
            selectedCount = selectedCount,
            onCountSelected = { selectedCount = it }
        )

        MySpacer(24.dp)

        /** 시간 선택 */
        TimeSection(
            selectedTime = selectedTime,
            onTimeSelected = { selectedTime = it }
        )

        MySpacer(24.dp)

        /** 닫기 버튼 **/
        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            border = BorderStroke(1.dp, MainBrown.copy(0.3f)),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = MainBrown
            )
        ) {
            Text(
                text = "닫기",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarSection(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    )

    val selectedLocalDate = remember(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let {
            Instant.ofEpochMilli(it)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        } ?: LocalDate.now()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MainBrown.copy(0.3f), RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .padding(4.dp)
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                title = null,
                headline = {
                    Text(
                        text = "${selectedLocalDate.year}년 ${selectedLocalDate.monthValue}월 ${selectedLocalDate.dayOfMonth}일",
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MainBrown,
                            textAlign = TextAlign.Center
                        ),
                    )
                },
                colors = DatePickerDefaults.colors(
                    containerColor = Color.White,
                    titleContentColor = MainBrown,
                    headlineContentColor = MainBrown,
                    weekdayContentColor = MainBrown.copy(alpha = 0.6f),
                    subheadContentColor = MainBrown,
                    yearContentColor = MainBrown,
                    currentYearContentColor = MainBrown,
                    selectedYearContentColor = Color.White,
                    selectedYearContainerColor = MainBrown,
                    dayContentColor = MainBrown,
                    selectedDayContentColor = Color.White,
                    selectedDayContainerColor = MainBrown,
                    todayContentColor = MainBrown,
                    todayDateBorderColor = MainBrown,
                )
            )
        }

        LaunchedEffect(datePickerState.selectedDateMillis) {
            datePickerState.selectedDateMillis?.let {
                onDateSelected(
                    Instant.ofEpochMilli(it)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                )
            }
        }
    }
}

fun generateTimeSlots(): List<String> {
    return (12..22).map { hour ->
        String.format("%02d:00", hour)
    }
}

@Composable
fun TimeSection(
    selectedTime: String?,
    onTimeSelected: (String) -> Unit
) {
    val timeList = remember { generateTimeSlots() }

    LazyRow(
        modifier = Modifier.padding(start = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(timeList) { time ->
            TimeChip(
                time = time,
                selected = time == selectedTime,
                onClick = { onTimeSelected(time) }
            )
        }
    }
}

@Composable
fun CountSection(
    selectedCount: Int,
    onCountSelected: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier.padding(start = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items((1..8).toList()) { count ->
            CountChip(
                count = count,
                selected = count == selectedCount,
                onClick = { onCountSelected(count) }
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Preview
@Composable
fun DrawerPreview() {
    ReservationDrawerContent({}, {})
}
