package com.ssafy.lasttable.feature.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.R
import com.ssafy.lasttable.core.component.CircleTextBox
import com.ssafy.lasttable.ui.theme.MainBrown


@Composable
fun LastTableItem(onItemClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .clickable { onItemClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.sample2),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(80.dp)
        )

        Column(
            modifier = Modifier.padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "런치 코스 A",
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MainBrown
                )
            )

            Text(
                text = "다양한 부위를 한 번에 즐길 수 있는 시그니처 코스",
                style = TextStyle(fontSize = 12.sp, color = MainBrown)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CircleTextBox("D-2")
                CircleTextBox("3명")
                CircleTextBox("11:30")
            }
        }
    }
}
