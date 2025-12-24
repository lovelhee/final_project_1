package com.ssafy.lasttable.ui.reservation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun ReservationConfirmSheet(
    menu: Menu,
    selectedDate: String,
    selectedTime: String,
    selectedCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "예약 정보 확인",
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MainBrown
            ),
            modifier = Modifier.padding(bottom = 30.dp)
        )

        ReservationInfoRow(label = "메뉴", value = menu.name)
        MySpacer(16.dp)
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 16.dp),
            color = MainBrown.copy(alpha = 0.1f)
        )

        ReservationInfoRow(label = "날짜", value = selectedDate)
        MySpacer(16.dp)
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 16.dp),
            color = MainBrown.copy(alpha = 0.1f)
        )

        ReservationInfoRow(label = "시간", value = selectedTime)
        MySpacer(16.dp)
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 16.dp),
            color = MainBrown.copy(alpha = 0.1f)
        )

        ReservationInfoRow(label = "인원", value = "${selectedCount}명")
        MySpacer(16.dp)
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 16.dp),
            color = MainBrown.copy(alpha = 0.1f)
        )

        ReservationInfoRow(
            label = "결제 금액",
            value = "${String.format("%,d", menu.price*selectedCount)}원",
            valueColor = MainBrown,
            valueFontWeight = FontWeight.Bold
        )

        MySpacer(32.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onDismiss,
                border = BorderStroke(1.dp, MainBrown.copy(0.3f)),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = MainBrown
                ),
                modifier = Modifier.weight(0.3f)
            ) {
                Text(
                    text = "취소",
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MainBrown,
                    contentColor = Color.White,
                ),
                modifier = Modifier.weight(0.7f)

            ) {
                Text(
                    text = "예약 확정",
                    fontWeight = FontWeight.SemiBold,
                )
            }

        }
    }
}