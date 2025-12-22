package com.ssafy.lasttable.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.components.EventCard
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.components.TodaySelectionRow
import com.ssafy.lasttable.ui.theme.LightGray
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun HomeScreen() {

    val viewModel: HomeViewModel = viewModel()
    val selectionList by viewModel.selectionList.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getSelectionList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            MySpacer(16.dp)
            // 이벤트 배너

            EventCard(
                itemList = listOf(
                    R.drawable.event1,
                    R.drawable.event1,
                    R.drawable.event1,
                    R.drawable.event1
                )
            )
        }

        item {
            MySpacer(10.dp, LightGray)

            // 오늘의 셰프 셀렉션
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = "오늘의 셰프 셀렉션",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainBrown
                    ),
                    modifier = Modifier.padding(vertical = 18.dp, horizontal = 24.dp)
                )
                TodaySelectionRow(selectionList)
            }
        }


        item {
            MySpacer(10.dp, LightGray)

            // 지금 놓치면 사라져요!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "지금 놓치면 사라져요!",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainBrown
                    ),
                    modifier = Modifier.padding(vertical = 18.dp)
                )

                // Last Table 내역...
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(bottom = 15.dp)
                        .background(MainBrown)
                ) {

                }

                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, MainBrown),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = MainBrown
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "코스 특가 보기",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 2.dp)
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MainBrown
                        )

                    }
                }

            }
        }
    }
}