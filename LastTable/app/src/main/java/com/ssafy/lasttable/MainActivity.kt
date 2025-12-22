package com.ssafy.lasttable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val jwt = getSharedPreferences("auth", MODE_PRIVATE).getString("jwt", null)
        android.util.Log.d("AUTH", "jwt=$jwt")

        setContent {
            MaterialTheme {
                MainScreen()
            }
        }
    }
}