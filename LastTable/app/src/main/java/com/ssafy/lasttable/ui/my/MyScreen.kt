package com.ssafy.lasttable.ui.my

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.components.TopBar
import com.ssafy.lasttable.ui.theme.MainBrown

// 예약 정보 데이터 클래스
data class ReservationInfo(
    val title: String,
    val date: String,
    val time: String,
    val headCount: Int,
    val imageRes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyScreen(navController: NavController) {
    // 예시 데이터 리스트
    val reservations = listOf(
        ReservationInfo("런치 코스 A", "2025.12.20(토)", "오후 2:00", 2, R.drawable.sample1),
        ReservationInfo("런치 코스 A", "2025.12.11(토)", "오후 2:00", 2, R.drawable.sample1),
        ReservationInfo("런치 코스 A", "2025.12.02(토)", "오후 2:00", 2, R.drawable.sample1),
        ReservationInfo("런치 코스 A", "2025.11.20(토)", "오후 2:00", 2, R.drawable.sample1)
    )

    Scaffold(
        topBar = { TopBar(navController = navController) },
        containerColor = Color.White
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
        ) {
            // 1. 프로필 영역
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_user),
                        contentDescription = "사용자 프로필",
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "정히공쥬 님",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // 내 정보 수정 버튼 (챗봇 버튼과 동일 스타일)
                    // MyScreen.kt 내의 버튼 부분 수정
                    Surface(
                        onClick = { /* 수정 페이지 이동 */ },
                        color = Color(0xFFF8F8F8), // 배경색 #F8F8F8
                        shape = RoundedCornerShape(30.dp),
                        shadowElevation = 0.dp,
                        // Modifier.border 대신 Surface의 border 파라미터 사용으로 흰색 틈 제거
                        border = BorderStroke(1.dp, Color(0xFFE0D9D6)), // 테두리 #E0D9D6
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            text = "내 정보 수정",
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )
                    }
                }
            }

            // 2. 중간 회색 빈 칸 (#F8F8F8)
            item {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .background(Color(0xFFF8F8F8))
                )
            }

            // 3. 내 예약 정보 섹션
            item {
                Text(
                    text = "내 예약 정보",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(24.dp)
                )
            }

            // 예약 정보 리스트
            items(reservations) { reservation ->
                ReservationItem(reservation)
            }
        }
    }
}

@Composable
fun ReservationItem(reservation: ReservationInfo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 예약 사진
        Image(
            painter = painterResource(id = reservation.imageRes),
            contentDescription = reservation.title,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(16.dp))

        // 코스명 및 상세 정보
        Column {
            Text(
                text = reservation.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${reservation.date} ${reservation.time} ${reservation.headCount}명",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MyScreenPreview() {
    val navController = rememberNavController()
    MyScreen(navController = navController)
}