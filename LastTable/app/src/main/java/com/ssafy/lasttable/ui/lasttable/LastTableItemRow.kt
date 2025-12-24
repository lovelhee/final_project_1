package com.ssafy.lasttable.ui.lasttable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.ui.components.CircleTextBox
import com.ssafy.lasttable.ui.theme.MainBrown
import java.text.SimpleDateFormat
import java.util.Locale


@Composable
fun LastTableItemRow(
    item: LastTableUiModel,
    onItemClick: () -> Unit
) {
    // 할인율 계산
    val discountRate = calculateDiscount(item.reservedAt) // item에 reservedAt이 있어야 함

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .clickable { onItemClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            AsyncImage(
                model = "${ApplicationClass.MENU_IMG_URL}${item.menuImg}",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                error = painterResource(R.drawable.sample2)
            )

            // 이미지 하단에 겹치는 할인율 뱃지
            Surface(
                color = Color.Red,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .clip(RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp)),
            ) {
                Text(
                    text = "$discountRate%",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.menuName,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MainBrown
                )
            )

            Text(
                text = item.menuDescription,
                style = TextStyle(fontSize = 12.sp, color = MainBrown)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CircleTextBox(item.dDayText)
                CircleTextBox(item.peopleText)
                CircleTextBox(item.timeText)
            }
        }
    }
}

fun calculateDiscount(reservedAt: String): Int {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA)
        val reserveDate = sdf.parse(reservedAt)
        val diffHours = (reserveDate.time - System.currentTimeMillis()) / (1000 * 60 * 60)

        when {
            diffHours <= 6 -> 30   // 6시간 이내 30%
            diffHours <= 24 -> 20  // 하루 이내 20%
            diffHours <= 72 -> 15  // 3일 이내 15%
            else -> 10             // 그 외 10%
        }
    } catch (e: Exception) {
        10
    }
}

