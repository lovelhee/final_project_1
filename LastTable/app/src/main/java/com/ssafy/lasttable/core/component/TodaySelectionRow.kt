package com.ssafy.lasttable.core.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun TodaySelectionRow(list: List<Pair<Int, String>>) { // 이미지 소스, 텍스트가 순서대로 들어옴
    LazyRow(
        modifier = Modifier.padding(horizontal = 18.dp)
    ) {
        items(list) { item ->
            Column(
                modifier = Modifier.padding(end = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .border(1.dp, MainBrown, RoundedCornerShape(16.dp)), // 크기 보려고 임시로 border 설정
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(item.first),
                        contentDescription = null,
                        contentScale = ContentScale.FillWidth,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.second,
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = MainBrown,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
    }
}
