package com.ssafy.lasttable.feature.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.ssafy.lasttable.ui.theme.MainBrown


@Composable
fun MenuItem() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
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
                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MainBrown)
            )

            Text(
                text = "다양한 부위를 한 번에 즐길 수 있는 시그니처 코스",
                style = TextStyle(fontSize = 12.sp, color = MainBrown)
            )

            Box(
                modifier = Modifier.background(MainBrown.copy(alpha = 0.3f), CircleShape).padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = "오늘의 셰프 셀렉션 니기리 7pcs",
                    style = TextStyle(fontSize = 10.sp, color = MainBrown)
                )
            }
        }

    }

}