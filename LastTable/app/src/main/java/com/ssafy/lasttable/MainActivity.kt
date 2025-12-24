package com.ssafy.lasttable

import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf

class MainActivity : ComponentActivity() {
    private val showNfcDialog = mutableStateOf(false)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        com.ssafy.lasttable.utils.Helper.initialize(applicationContext) { msg ->
            android.util.Log.d("MainActivity_AI", "사전 로딩 결과: $msg")
        }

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
            val data: Uri? = intent.data
            if (data?.scheme == "lasttable" && data.host == "arrival") {
                showNfcDialog.value = true

            } else {
                showNfcDialog.value = true
            }
        }
    }
}