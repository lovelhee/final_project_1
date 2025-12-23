package com.ssafy.lasttable

import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf

class MainActivity : ComponentActivity() {

    private val showNfcDialog = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkNfcIntent(intent)

        val jwt = getSharedPreferences("auth", MODE_PRIVATE).getString("jwt", null)
        android.util.Log.d("AUTH", "jwt=$jwt")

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
}