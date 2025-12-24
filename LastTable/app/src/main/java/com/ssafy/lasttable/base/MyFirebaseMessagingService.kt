package com.ssafy.lasttable.base

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ssafy.lasttable.MainActivity
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.notification.NotificationItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "FCM_Service_싸피"

class MyFirebaseMessagingService : FirebaseMessagingService() {

    // 새로운 토큰이 생성될 때마다 호출
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "새로운 FCM 토큰: $token")

        // 서버에 토큰 전송
        sendTokenToServer(token)
    }

    // 메시지 수신
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d(TAG, "메시지 수신: ${message.from}")

        // 알림 데이터 추출
        val title = message.notification?.title ?: message.data["title"] ?: "LastTable"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        val type = message.data["type"] ?: "default"

        // 알림 표시
        sendNotification(title, body, type)

        saveNotificationToLocal(title, body)
    }

    private fun sendNotification(title: String, body: String, type: String) {
        val notificationManager =
            getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ApplicationClass.CHANNEL_ID,
                "LastTable 알림",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "주문 및 예약 알림"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // 알림 클릭 시 실행할 Intent
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("notification_type", type)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // 알림 생성
        val notification = NotificationCompat.Builder(this, ApplicationClass.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun saveNotificationToLocal(title: String, body: String) {
        val sharedPref = getSharedPreferences("fcm_history", MODE_PRIVATE)
        val gson = Gson()

        // 기존 데이터 가져오기
        val json = sharedPref.getString("notifications", "[]")
        val typeToken = object : TypeToken<MutableList<NotificationItem>>() {}.type
        val notificationList: MutableList<NotificationItem> = gson.fromJson(json, typeToken)

        // 현재 시간 포맷팅
        val currentTime = SimpleDateFormat("HH:mm", Locale.KOREA).format(Date())
        val now = System.currentTimeMillis()

        // 새 알림 추가 (가장 앞에 추가하여 최신순 정렬)
        val newItem = NotificationItem(
            id = now.toInt(), // 혹은 now (Long 타입일 때)
            type = title,
            content = body,
            time = currentTime,
            timestamp = now,
            isNew = true
        )

        notificationList.add(0, newItem)

        // 최대 저장 개수 제한 (예: 최근 50개만)
        if (notificationList.size > 50) notificationList.removeAt(50)
        sharedPref.edit().putString("notifications", gson.toJson(notificationList)).apply()
    }

    private fun sendTokenToServer(token: String) {
        Log.d(TAG, "서버에 토큰 전송 필요: $token")
    }
}