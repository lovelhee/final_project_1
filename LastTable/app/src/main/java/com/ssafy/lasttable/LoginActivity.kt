package com.ssafy.lasttable

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.ssafy.lasttable.ui.login.LoginScreen
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class LoginActivity : ComponentActivity() {

    private lateinit var googleClient: GoogleSignInClient

    private val BASE_URL = "http://192.168.32.97:9987" // ✅ 공쥬님 서버 포트 9987
    private val RC_GOOGLE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webClientId = getString(R.string.server_web_client_id)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(webClientId) // ✅ 이게 핵심 (idToken 받기)
            .build()

        googleClient = GoogleSignIn.getClient(this, gso)

        setContent {
            LoginScreen(
                onGoogleLoginClick = { startGoogleLogin() },
                onEmailLoginClick = { },
                onSignUpClick = { },
                onInquiryClick = {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            )
        }
    }

    private fun startGoogleLogin() {
        val intent = googleClient.signInIntent
        startActivityForResult(intent, RC_GOOGLE)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_GOOGLE) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken

                if (idToken.isNullOrBlank()) {
                    Log.e("LOGIN", "idToken is null")
                    return
                }

                // ✅ 서버에 idToken 보내기
                sendIdTokenToServer(idToken)

            } catch (e: ApiException) {
                Log.e("LOGIN", "Google sign-in failed", e)
            }
        }
    }

    private fun sendIdTokenToServer(idToken: String) {
        val client = OkHttpClient()

        val json = JSONObject().apply {
            put("idToken", idToken)
        }.toString()

        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("$BASE_URL/api/auth/google")
            .post(body)
            .build()

        Thread {
            try {
                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                Log.d("LOGIN", "server code=${response.code}, body=$responseBody")

                // ✅ 1) 성공 체크
                if (!response.isSuccessful || responseBody.isNullOrBlank()) {
                    Log.e("LOGIN", "server login failed: code=${response.code}")
                    return@Thread
                }

                // ✅ 2) accessToken 파싱
                val obj = JSONObject(responseBody)
                val accessToken = obj.optString("accessToken")  // 서버 응답 키
                if (accessToken.isNullOrBlank()) {
                    Log.e("LOGIN", "accessToken is null. body=$responseBody")
                    return@Thread
                }

                // ✅ 3) 토큰 저장
                getSharedPreferences("auth", MODE_PRIVATE)
                    .edit()
                    .putString("jwt", accessToken)
                    .apply()

                // ✅ 4) 메인으로 이동 (UI 쓰레드에서)
                runOnUiThread {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }

            } catch (e: Exception) {
                Log.e("LOGIN", "server login failed", e)
            }
        }.start()
    }

}