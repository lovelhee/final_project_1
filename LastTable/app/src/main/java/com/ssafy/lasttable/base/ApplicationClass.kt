package com.ssafy.lasttable.base

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.ssafy.lasttable.ui.notification.NotificationItem
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApplicationClass : Application() {
    companion object {
        const val SERVER_URL = "http://192.168.32.98:9987/"

        const val SELECTION_IMG_URL = "${SERVER_URL}images/selection/"
        const val MENU_IMG_URL = "${SERVER_URL}images/menu/"

        lateinit var retrofit: Retrofit

        lateinit var sharedPreferences: SharedPreferences

        // 모든 퍼미션 관련 배열
        val requiredPermissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT
        )

        const val CHANNEL_ID = "lasttable_channel"

        /**
         * 저장된 UserId를 가져오는 공통 메서드
         */
        fun getSavedUserId(): String {
            return sharedPreferences.getString("userId", "test") ?: "test"
        }

        fun markAllAsRead(context: Context) {
            val sharedPref = context.getSharedPreferences("fcm_history", Context.MODE_PRIVATE)
            val gson = Gson()
            val json = sharedPref.getString("notifications", "[]") ?: "[]"
            val typeToken = object : TypeToken<MutableList<NotificationItem>>() {}.type
            val list: MutableList<NotificationItem> = gson.fromJson(json, typeToken) ?: mutableListOf()

            // 모든 알림의 isNew를 false로 변경
            list.forEach { it.isNew = false }
            sharedPref.edit().putString("notifications", gson.toJson(list)).apply()
        }
    }

    override fun onCreate() {
        super.onCreate()

        sharedPreferences = getSharedPreferences("auth", MODE_PRIVATE)

        // 알림 채널 생성 (안드로이드 8.0 이상에서만 필요)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "LastTable 알림",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "주문 및 예약 알림"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }

        val okHttpClient = OkHttpClient.Builder()
            .readTimeout(5000, TimeUnit.MILLISECONDS)
            .connectTimeout(5000, TimeUnit.MILLISECONDS)
            // 로그캣에 okhttp.OkHttpClient로 검색하면 http 통신 내용을 보여줍니다.
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .addInterceptor(AddCookiesInterceptor())
            .addInterceptor(ReceivedCookiesInterceptor()).build()

        // 앱이 처음 생성되는 순간, retrofit 인스턴스를 생성
        retrofit = Retrofit.Builder()
            .baseUrl(SERVER_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(okHttpClient)
            .build()
    }

    val gson: Gson = GsonBuilder()
        .setLenient()
        .create()
}
