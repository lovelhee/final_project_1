package com.ssafy.lasttable.ui.my

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.ssafy.lasttable.LoginActivity
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.data.remote.model.Reservation
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyScreen(navController: NavController) {
    val context = LocalContext.current
    val sharedPref = remember { context.getSharedPreferences("auth", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()

    var userName by remember { mutableStateOf(sharedPref.getString("userName", "고객") ?: "고객") }
    val userId = sharedPref.getString("userId", "") ?: ""
    var reservations by remember { mutableStateOf<List<Reservation>>(emptyList()) }

    var isEditing by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf(userName) }

    val sheetState = rememberModalBottomSheetState()
    var showCancelSheet by remember { mutableStateOf(false) }
    var selectedReservation by remember { mutableStateOf<Reservation?>(null) }
    var selectedMenu by remember { mutableStateOf<Menu?>(null) }

    fun loadData() {
        scope.launch {
            try {
                val res = RetrofitUtil.reservationService.getReservationsByUserId(userId)
                if (res.isSuccessful) reservations = res.body() ?: emptyList()
            } catch (e: Exception) {
                android.util.Log.e("MyScreen", "Error: ${e.message}")
            }
        }
    }

    LaunchedEffect(userId) { loadData() }

    if (showCancelSheet && selectedReservation != null && selectedMenu != null) {
        ModalBottomSheet(
            onDismissRequest = { showCancelSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            ReservationCancelSheet(
                menu = selectedMenu!!,
                reservation = selectedReservation!!,
                onDismiss = { showCancelSheet = false },
                onConfirm = {
                    scope.launch {
                        try {
                            RetrofitUtil.reservationService.cancelReservation(
                                selectedReservation!!.reservationId,
                                selectedReservation!!
                            )
                            loadData()
                            showCancelSheet = false
                        } catch (e: Exception) {
                            Toast.makeText(context, "취소 실패", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }

    Scaffold(containerColor = Color.White) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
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
                            .size(100.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isEditing) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            modifier = Modifier
                                .width(200.dp)
                                .height(60.dp),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MainBrown,
                                unfocusedBorderColor = Color(0xFFE0D9D6),
                                cursorColor = MainBrown,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                    } else {
                        Text(
                            text = "$userName 님",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isEditing) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    isEditing = false
                                    nameInput = userName
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                                shape = RoundedCornerShape(30.dp)
                            ) {
                                Text("취소", fontSize = 13.sp, color = Color.White)
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        try {
                                            val res = RetrofitUtil.userService.updateUserName(userId, mapOf("name" to nameInput))
                                            if (res.isSuccessful) {
                                                sharedPref.edit { putString("userName", nameInput) }
                                                userName = nameInput
                                                isEditing = false
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "수정 실패", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MainBrown),
                                shape = RoundedCornerShape(30.dp)
                            ) {
                                Text("저장", fontSize = 13.sp, color = Color.White)
                            }
                        }
                    } else {
                        Surface(
                            onClick = { isEditing = true },
                            color = Color(0xFFF8F8F8),
                            shape = RoundedCornerShape(30.dp),
                            border = BorderStroke(1.dp, Color(0xFFE0D9D6))
                        ) {
                            Text(
                                text = "내 정보 수정",
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "로그아웃",
                            fontSize = 14.sp,
                            color = Color(0xFF747775),
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clickable {
                                    sharedPref.edit {
                                        clear()
                                    }
                                    val intent = Intent(context, LoginActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }
                                    context.startActivity(intent)

                                    (context as? android.app.Activity)?.finish()
                                }
                                .padding(4.dp)
                        )
                    }
                }
            }

            item {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .background(Color(0xFFF8F8F8))
                )
            }

            item {
                Text(
                    text = "내 예약 정보",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(24.dp)
                )
            }

            items(reservations) { reservation ->
                ReservationItem(
                    reservation = reservation,
                    onItemClick = { menu ->
                        if (isFutureDate(reservation.reservedAt)) {
                            selectedReservation = reservation
                            selectedMenu = menu
                            showCancelSheet = true
                        } else {
                            Toast.makeText(context, "지나간 예약은 취소할 수 없습니다.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun ReservationItem(
    reservation: Reservation,
    onItemClick: (Menu) -> Unit
) {
    var menuInfo by remember { mutableStateOf<Menu?>(null) }

    val isFuture = remember(reservation.reservedAt) { isFutureDate(reservation.reservedAt) }

    val displayDate = remember(reservation.reservedAt) {
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val date = inputFormat.parse(reservation.reservedAt)
            date?.let { outputFormat.format(it) } ?: reservation.reservedAt
        } catch (e: Exception) {
            reservation.reservedAt.take(16)
        }
    }

    LaunchedEffect(reservation.menuId) {
        try {
            val response = RetrofitUtil.reservationService.getMenu(reservation.menuId)
            menuInfo = response
        } catch (e: Exception) {
            android.util.Log.e("RESERVATION_ITEM", "메뉴 정보 로드 실패", e)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isFuture && reservation.status == "RESERVED") {
                menuInfo?.let { onItemClick(it) }
            }
            .padding(horizontal = 24.dp, vertical = 12.dp)
        .alpha(if (isFuture) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = "${ApplicationClass.MENU_IMG_URL}${menuInfo?.img}",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
            placeholder = painterResource(R.drawable.sample2),
            error = painterResource(R.drawable.sample2)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = menuInfo?.name ?: "불러오는 중...",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                // ✅ 수정된 displayDate 사용 (시:분 까지만 표시)
                text = "$displayDate | ${reservation.peopleCount}명",
                fontSize = 13.sp,
                color = Color.Gray
            )
            if (reservation.status != "RESERVED") {
                Text(
                    text = "취소됨",
                    fontSize = 12.sp,
                    color = Color.Red,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ReservationCancelSheet(menu: Menu, reservation: Reservation, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("예약 취소 확인", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MainBrown), modifier = Modifier.padding(bottom = 20.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("메뉴", color = Color.Gray)
            Text(menu.name, fontWeight = FontWeight.Medium)
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFFEEEEEE))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("날짜", color = Color.Gray)
            Text(reservation.reservedAt, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(30.dp))
        Text("정말로 예약을 취소하시겠습니까?", textAlign = TextAlign.Center, color = Color.Gray)
        Spacer(Modifier.height(20.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onDismiss, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5), contentColor = Color.Black), shape = RoundedCornerShape(8.dp)) { Text("닫기") }
            Button(onClick = onConfirm, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MainBrown), shape = RoundedCornerShape(8.dp)) { Text("예약 취소") }
        }
        Spacer(Modifier.height(20.dp))
    }
}

fun isFutureDate(dateStr: String): Boolean {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val date = sdf.parse(dateStr)
        date?.after(Date()) ?: false
    } catch (e: Exception) { false }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MyScreenPreview() {
    val navController = rememberNavController()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column {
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
                        .size(100.dp)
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

                Surface(
                    onClick = { },
                    color = Color(0xFFF8F8F8),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(1.dp, Color(0xFFE0D9D6))
                ) {
                    Text(
                        text = "내 정보 수정",
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(Color(0xFFF8F8F8))
            )

            Text(
                text = "내 예약 정보",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(24.dp)
            )

            val sampleReservations = listOf(
                Pair("런치 코스 A", "2025.12.20(토) 오후 2:00 2명"),
                Pair("런치 코스 A", "2025.12.11(토) 오후 2:00 2명")
            )

            sampleReservations.forEach { (title, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sample1),
                        contentDescription = null,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = desc, fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}