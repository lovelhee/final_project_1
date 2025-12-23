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
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.UserService
import com.ssafy.lasttable.data.repository.UserRepository
import com.ssafy.lasttable.ui.login.LoginEmailScreen
import com.ssafy.lasttable.ui.login.SignUpScreen
import com.ssafy.lasttable.ui.login.SignUpViewModel

class LoginActivity : ComponentActivity() {

    private lateinit var googleClient: GoogleSignInClient

    private val BASE_URL = "http://192.168.32.97:9987"
    private val RC_GOOGLE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("705822152420-860luia13c3p1f61orstdi1d8g47csf6.apps.googleusercontent.com")
            .requestEmail()
            .build()

        googleClient = GoogleSignIn.getClient(this, gso)

        val userService = RetrofitUtil.userService
        val userRepository = UserRepository(userService)

        setContent {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "login") {
                composable("login") {
                    LoginScreen(
                        onGoogleLoginClick = { startGoogleLogin() },
                        onEmailLoginClick = { navController.navigate("email_login") },
                        onSignUpClick = { navController.navigate("signup") },
                        onInquiryClick = { /* 메인 이동 */ }
                    )
                }

                composable("email_login") {
                    LoginEmailScreen(
                        onBack = { navController.popBackStack() },
                        onSignUpClick = { navController.navigate("signup") },
                        onLoginClick = { email, pwd ->
                            // 나중에 여기에 로그인 API 기능을 입히면 됩니다.
                        }
                    )
                }

                composable("signup") {
                    val signUpViewModel: SignUpViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return SignUpViewModel(userRepository) as T
                            }
                        }
                    )

                    SignUpScreen(
                        viewModel = signUpViewModel,
                        onBack = { navController.popBackStack() },
                        onSignUpComplete = {
                            navController.navigate("login") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }
            }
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

                if (!response.isSuccessful || responseBody.isNullOrBlank()) {
                    Log.e("LOGIN", "server login failed: code=${response.code}")
                    return@Thread
                }

                val obj = JSONObject(responseBody)
                val accessToken = obj.optString("accessToken")
                if (accessToken.isNullOrBlank()) {
                    Log.e("LOGIN", "accessToken is null. body=$responseBody")
                    return@Thread
                }

                getSharedPreferences("auth", MODE_PRIVATE)
                    .edit {
                        putString("jwt", accessToken)
                    }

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