package com.ssafy.lasttable.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.ui.theme.MainBrown
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CustomCalendar(
    selectedDateMillis: Long,
    onDateSelected: (Long) -> Unit
) {
    // 1. 현재 화면에 보여줄 기준 날짜 상태 (월 이동을 위해 필요)
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }

    // 2. 월이 변경될 때마다 날짜 리스트 다시 계산
    val days = remember(currentMonth) { getDaysInMonth(currentMonth) }
    val sdf = SimpleDateFormat("d", Locale.getDefault())

    val todayCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val today = todayCal.time

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MainBrown.copy(0.15f), RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, start = 10.dp, end = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 이전달 버튼
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable {
                        val newCal = currentMonth.clone() as Calendar
                        newCal.add(Calendar.MONTH, -1)
                        currentMonth = newCal
                    }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MainBrown
                )
            }

            // 현재 년 월
            Text(
                text = SimpleDateFormat("yyyy년 MM월", Locale.getDefault()).format(currentMonth.time),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MainBrown
                )
            )

            // 다음달 버튼
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable {
                        val newCal = currentMonth.clone() as Calendar
                        newCal.add(Calendar.MONTH, 1)
                        currentMonth = newCal
                    }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MainBrown
                )
            }
        }

        // 요일 헤더 (일~토)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val weekDays = listOf("일", "월", "화", "수", "목", "금", "토")
            weekDays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = MainBrown.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 날짜 그리드
        val rows = days.chunked(7)
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                week.forEach { date ->

                    val isPast = date?.before(today) == true

                    val isSelected = if (date != null) {
                        val selCal = Calendar.getInstance().apply {
                            timeInMillis = selectedDateMillis
                        }
                        val dateCal = Calendar.getInstance().apply { time = date }
                        selCal.get(Calendar.YEAR) == dateCal.get(Calendar.YEAR) &&
                                selCal.get(Calendar.DAY_OF_YEAR) == dateCal.get(Calendar.DAY_OF_YEAR)
                    } else false

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MainBrown else Color.Transparent)
                            .clickable(
                                enabled = date != null && !isPast,
                                onClick = { date?.let { onDateSelected(it.time) } }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (date != null) {
                            Text(
                                text = sdf.format(date),
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = when {
                                    isSelected -> Color.White
                                    isPast -> MainBrown.copy(alpha = 0.3f)
                                    else -> MainBrown
                                }
                            )
                        }
                    }
                }

            }
        }
    }
}

fun getDaysInMonth(calendar: Calendar): List<Date?> {
    val days = mutableListOf<Date?>()
    val tempCal = calendar.clone() as Calendar
    tempCal.set(Calendar.DAY_OF_MONTH, 1)

    // 1일 앞의 빈 공간 채우기
    val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - 1
    repeat(firstDayOfWeek) { days.add(null) }

    // 실제 날짜 채우기
    val maxDay = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    repeat(maxDay) {
        days.add(tempCal.time)
        tempCal.add(Calendar.DAY_OF_MONTH, 1)
    }

    while (days.size % 7 != 0) {
        days.add(null)
    }

    return days
}