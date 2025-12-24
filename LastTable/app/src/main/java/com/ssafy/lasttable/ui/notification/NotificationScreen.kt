package com.ssafy.lasttable.ui.notification

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ssafy.lasttable.base.ApplicationClass

data class NotificationItem(
    val id: Int,
    val type: String,
    val content: String,
    val time: String,
    val timestamp: Long,
    var isNew: Boolean
)

@Composable
fun NotificationScreen() {
    val context = LocalContext.current

    // SharedPreferences에서 데이터 로드
    val notifications = remember {
        val sharedPref = context.getSharedPreferences("fcm_history", Context.MODE_PRIVATE)
        val json = sharedPref.getString("notifications", "[]")
        val typeToken = object : TypeToken<List<NotificationItem>>() {}.type
        Gson().fromJson<List<NotificationItem>>(json, typeToken) ?: emptyList()
    }

    // 화면이 소멸될 때(나갈 때) 실행되는 효과
    DisposableEffect(Unit) {
        onDispose {
            ApplicationClass.markAllAsRead(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Text(
            text = "알림",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("알림 내역이 없습니다.")
            }
        } else {
            LazyColumn {
                // 새로운 알림 (오늘 받은 알림 등 기준 설정 가능)
                val newNotifications = notifications.filter { it.isNew }
                if (newNotifications.isNotEmpty()) {
                    item { SectionTitle("새로운 알림") }
                    items(newNotifications) { notification ->
                        NotificationRow(notification)
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }

                // 지난 알림
                val oldNotifications = notifications.filter { !it.isNew }
                if (oldNotifications.isNotEmpty()) {
                    item { SectionTitle("지난 알림") }
                    items(oldNotifications) { notification ->
                        NotificationRow(notification)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun NotificationRow(notification: NotificationItem) {
    val backgroundColor = if (notification.isNew) Color(0xFFE6E3E2) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(vertical = 16.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (notification.type.contains("확정")) Icons.Default.Check else Icons.Default.Favorite,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = Color(0xFF4E342E)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1.0f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = notification.type,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = notification.time,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notification.content,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotificationScreenPreview() {
    NotificationScreen()
}