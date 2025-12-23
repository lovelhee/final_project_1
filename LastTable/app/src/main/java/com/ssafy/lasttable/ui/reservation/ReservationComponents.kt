package com.ssafy.lasttable.ui.reservation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.ui.components.CountChip
import com.ssafy.lasttable.ui.components.CustomCalendar
import com.ssafy.lasttable.ui.components.TimeChip
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun CalendarSection(
    selectedDateMillis: Long,
    onDateSelected: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        CustomCalendar(
            selectedDateMillis = selectedDateMillis,
            onDateSelected = onDateSelected
        )
    }
}

@Composable
fun TimeSection(
    availableTimes: List<String>,
    selectedTime: String?,
    onTimeSelected: (String) -> Unit,
    isLoading: Boolean = false
) {
    if (isLoading) {
        Text(
            text = "예약 가능 시간을 불러오는 중...",
            style = TextStyle(
                fontSize = 12.sp,
                color = MainBrown.copy(alpha = 0.6f)
            ),
            modifier = Modifier.padding(start = 20.dp)
        )
    } else if (availableTimes.isEmpty()) {
        Text(
            text = "예약 가능한 시간이 없습니다",
            style = TextStyle(
                fontSize = 12.sp,
                color = MainBrown.copy(alpha = 0.6f)
            ),
            modifier = Modifier.padding(start = 20.dp)
        )
    } else {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(availableTimes) { time ->
                TimeChip(
                    time = time,
                    selected = time == selectedTime,
                    onClick = { onTimeSelected(time) }
                )
            }
        }
    }
}

@Composable
fun CountSection(
    selectedCount: Int,
    onCountSelected: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp),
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

@Composable
fun ReservationInfoRow(
    label: String,
    value: String,
    valueColor: Color = MainBrown,
    valueFontWeight: FontWeight = FontWeight.Normal
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MainBrown.copy(alpha = 0.6f)
            )
        )
        Text(
            text = value,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = valueFontWeight,
                color = valueColor
            )
        )
    }
}