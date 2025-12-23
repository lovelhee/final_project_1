package com.ssafy.lasttable.ui.reservation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.theme.MainBrown
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ReservationSelectionSheet(
    viewModel: ReservationViewModel,
    menuId: Long,
    onNextClick: (String, String, Int) -> Unit,
) {
    val calendar = remember { Calendar.getInstance() }
    var selectedDateMillis by remember { mutableStateOf(calendar.timeInMillis) }
    var selectedTime by remember { mutableStateOf<String?>(null) }
    var selectedCount by remember { mutableStateOf(1) }

    val availableTimes by viewModel.availableTimes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 10.dp)
    ) {
        CalendarSection(
            selectedDateMillis = selectedDateMillis,
            onDateSelected = { dateMillis ->
                selectedDateMillis = dateMillis
                selectedTime = null

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val selectedDate = dateFormat.format(Date(dateMillis))
                viewModel.fetchAvailableTimes(menuId, selectedDate)
            }
        )

        CountSection(
            selectedCount = selectedCount,
            onCountSelected = { selectedCount = it }
        )

        MySpacer(20.dp)

        TimeSection(
            availableTimes = availableTimes,
            selectedTime = selectedTime,
            onTimeSelected = { selectedTime = it },
            isLoading = isLoading
        )

        MySpacer(20.dp)

        Button(
            onClick = {
                selectedTime?.let { time ->
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val selectedDate = dateFormat.format(Date(selectedDateMillis))
                    onNextClick(selectedDate, time, selectedCount)
                }
            },
            enabled = selectedTime != null && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MainBrown,
                contentColor = Color.White,
                disabledContainerColor = MainBrown.copy(alpha = 0.3f),
                disabledContentColor = Color.White.copy(alpha = 0.5f)
            )
        ) {
            Text(
                text = "다음",
                fontWeight = FontWeight.SemiBold
            )
        }

        MySpacer(12.dp)
    }
}