package com.ssafy.lasttable.feature.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.R
import com.ssafy.lasttable.core.component.MySpacer
import com.ssafy.lasttable.core.component.ReserveBottomBar
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun MenuDetailScreen() {
    Scaffold(
        modifier = Modifier.background(Color.White),
        bottomBar = { ReserveBottomBar() }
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
                    text = "런치 코스 A",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainBrown
                    )
                )
            }

            item {
                Text(
                    "다양한 부위를 한 번에 즐길 수 있는\nLAST TABLE의 시그니처 코스",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MainBrown.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                )
            }

            item {
                MySpacer(20.dp)
                Image(
                    painter = painterResource(R.drawable.sample3),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.0f)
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