package com.ssafy.lasttable.base

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ssafy.lasttable.MainActivity
import com.ssafy.lasttable.R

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
    }

    private fun sendNotification(title: String, body: String, type: String) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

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

    private fun sendTokenToServer(token: String) {
        Log.d(TAG, "서버에 토큰 전송 필요: $token")
    }
}