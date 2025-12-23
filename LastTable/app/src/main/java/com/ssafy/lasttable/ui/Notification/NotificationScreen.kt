package com.ssafy.lasttable.ui.Notification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NotificationItem(
    val id: Int,
    val type: String,
    val content: String,
    val time: String,
    val isNew: Boolean
)

@Composable
fun NotificationScreen() {
    val notifications = listOf(
        NotificationItem(1, "예약 확정", "예약이 확정되었습니다.", "3시간 전", true),
        NotificationItem(2, "예약 취소", "예약이 취소되었습니다.", "3시간 전", true),
        NotificationItem(3, "예약 확정", "예약이 확정되었습니다.", "5시간 전", false),
        NotificationItem(4, "예약 취소", "예약이 취소되었습니다.", "5시간 전", false)
    )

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

        LazyColumn {
            item {
                SectionTitle("새로운 알림")
            }
            items(notifications.filter { it.isNew }) { notification ->
                NotificationRow(notification)
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            item {
                SectionTitle("지난 알림")
            }
            items(notifications.filter { !it.isNew }) { notification ->
                NotificationRow(notification)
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
            imageVector = if (notification.type.contains("확정")) Icons.Default.Check else Icons.Default.Close,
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