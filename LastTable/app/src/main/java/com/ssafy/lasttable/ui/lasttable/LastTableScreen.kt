package com.ssafy.lasttable.ui.lasttable

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.reservation.ReservationInfoRow
import com.ssafy.lasttable.ui.reservation.ReservationViewModel
import com.ssafy.lasttable.ui.theme.MainBrown

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun LastTableScreen(
    reservationId: Long? = null,
) {
    val lViewModel: LastTableViewModel = viewModel()
    val rViewModel: ReservationViewModel = viewModel()

    val list by lViewModel.lastTables.collectAsState()
    val lastTable by lViewModel.lastTable.collectAsState()

    var showConfirm by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<LastTableUiModel?>(null) }

    LaunchedEffect(reservationId) {
        lViewModel.loadLastTables()

        if (reservationId != null) {
            lViewModel.loadLastTablesById(reservationId)
        }
    }

    // 단건 조회 완료 시 자동 다이얼로그
    LaunchedEffect(lastTable) {
        if (lastTable.reservationId > 0) {
            selectedItem = lastTable
            showConfirm = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // 상단 배너
        Image(
            painter = painterResource(R.drawable.sample4),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )
        MySpacer(20.dp)

        // 리스트
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(list) {
                LastTableItemRow(
                    item = it,
                    onItemClick = {
                        selectedItem = it
                        showConfirm = true
                    }
                )

            }
        }
    }

    if (showConfirm) {
        selectedItem?.let { item ->
            val discountRate = calculateDiscount(item.reservedAt)
            val finalPrice = item.depositAmount * (100 - discountRate) / 100

            AlertDialog(
                onDismissRequest = { showConfirm = false },
                confirmButton = {
                    Button(
                        onClick = {
                            rViewModel.claimReservation(
                                item = item,
                                onSuccess = {
                                    showConfirm = false
                                    lViewModel.loadLastTables()
                                },
                                onError = { }
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MainBrown,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("예약 확정")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showConfirm = false },
                        border = BorderStroke(1.dp, MainBrown.copy(0.3f)),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MainBrown
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("취소")
                    }
                },
                containerColor = Color.White,
                text = {
                    val item = selectedItem!!

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "예약 정보 확인",
                            style = androidx.compose.ui.text.TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MainBrown
                            ),
                            modifier = Modifier.padding(bottom = 30.dp)
                        )

                        ReservationInfoRow(
                            label = "메뉴",
                            value = item.menuName
                        )

                        MySpacer(16.dp)
                        HorizontalDivider(
                            modifier = Modifier.padding(bottom = 16.dp),
                            color = MainBrown.copy(alpha = 0.1f)
                        )

                        ReservationInfoRow(
                            label = "날짜",
                            value = item.dateText
                        )

                        MySpacer(16.dp)
                        HorizontalDivider(
                            modifier = Modifier.padding(bottom = 16.dp),
                            color = MainBrown.copy(alpha = 0.1f)
                        )


                        ReservationInfoRow(
                            label = "인원",
                            value = item.peopleText
                        )

                        MySpacer(16.dp)
                        HorizontalDivider(
                            modifier = Modifier.padding(bottom = 16.dp),
                            color = MainBrown.copy(alpha = 0.1f)
                        )

                        ReservationInfoRow(
                            label = "결제 금액",
                            // 할인가와 할인율을 같이 보여주면 더 좋숭!
                            value = "${String.format("%,d", finalPrice)}원 ($discountRate% 할인)",
                            valueColor = Color.Red, // 강조!
                            valueFontWeight = FontWeight.Bold
                        )

                        // 원가에 취소선 그어서 보여주고 싶다면 아래처럼 추가 가능
                        Text(
                            text = "기존 금액: ${String.format("%,d", item.depositAmount)}원",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            style = androidx.compose.ui.text.TextStyle(
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                            )
                        )
                    }
                }
            )
        }
    }
}