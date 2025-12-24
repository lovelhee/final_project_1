package com.ssafy.lasttable

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.ActivityCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.ssafy.lasttable.data.remote.FcmTokenRequest
import com.ssafy.lasttable.data.remote.RetrofitUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val TAG = "MainActivity_싸피"

class MainActivity : ComponentActivity() {

    private val showNfcDialog = mutableStateOf(false)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkNfcIntent(intent)

        val jwt = getSharedPreferences("auth", MODE_PRIVATE).getString("jwt", null)
        Log.d("AUTH", "jwt=$jwt")

        // 알림 권한 요청
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission()
        }

        // FCM 토큰 가져오기
        getFCMToken("test")

        setContent {
            MaterialTheme {
                MainScreen(showNfcDialog)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        checkNfcIntent(intent)
    }

    private fun checkNfcIntent(intent: Intent?) {
        if (NfcAdapter.ACTION_NDEF_DISCOVERED == intent?.action) {
            // URI 스키마 확인 (선택 사항)
            val data: Uri? = intent.data
            if (data?.scheme == "lasttable" && data.host == "arrival") {
                showNfcDialog.value = true
            } else {
                // 일반 텍스트 태그일 경우 기존처럼 처리
                showNfcDialog.value = true
            }
        }
    }

    /**
     * 🔥 FCM 토큰 가져오기
     */
    private fun getFCMToken(userId: String) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "토큰 발급 실패", task.exception)
                return@addOnCompleteListener
            }

            val token = task.result
            Log.d(TAG, "FCM 토큰: $token")

            // 매번 앱 실행할 때마다 토큰을 확인하도록 로그 찍기
            sendTokenToServer(userId, token)
        }
    }

    /**
     * 📡 서버로 FCM 토큰 전송
     */
    private fun sendTokenToServer(userId: String, token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 서버로 전송
                RetrofitUtil.fcmService.updateFcmToken(
                    FcmTokenRequest(
                        userId = userId,
                        fcmToken = token
                    )
                )
                Log.d(TAG, "FCM 토큰 서버 저장 성공: $token")
            } catch (e: Exception) {
                Log.e(TAG, "토큰 서버 저장 실패", e)
            }
        }
    }
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun requestNotificationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            1001
        )
    }
}