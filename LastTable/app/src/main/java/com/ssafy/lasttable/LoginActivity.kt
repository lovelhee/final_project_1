package com.ssafy.lasttable

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch
import androidx.core.net.toUri

class LoginActivity : ComponentActivity() {

    private lateinit var googleClient: GoogleSignInClient

    private val BASE_URL = "http://192.168.32.98:9987"
    private val RC_GOOGLE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("auth", MODE_PRIVATE)
        val savedToken = sharedPref.getString("jwt", null)

        if (!savedToken.isNullOrBlank()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("705822152420-860luia13c3p1f61orstdi1d8g47csf6.apps.googleusercontent.com")
            .requestEmail()
            .build()

        googleClient = GoogleSignIn.getClient(this, gso)

        val userService = RetrofitUtil.userService
        val userRepository = UserRepository(userService)

        setContent {
            val navController = rememberNavController()
            val context = androidx.compose.ui.platform.LocalContext.current

            NavHost(navController = navController, startDestination = "login") {
                composable("login") {
                    LoginScreen(
                        onGoogleLoginClick = { startGoogleLogin() },
                        onEmailLoginClick = { navController.navigate("email_login") },
                        onSignUpClick = { navController.navigate("signup") },
                        onInquiryClick = {
                            val phoneNumber = "051-789-4321"
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = "tel:$phoneNumber".toUri()
                            }
                            context.startActivity(intent)
                        }
                    )
                }

                composable("email_login") {
                    val coroutineScope = rememberCoroutineScope()
                    val context = androidx.compose.ui.platform.LocalContext.current

                    LoginEmailScreen(
                        onBack = { navController.popBackStack() },
                        onSignUpClick = { navController.navigate("signup") },
                        onLoginClick = { id, password ->
                            coroutineScope.launch {
                                try {
                                    val request = com.ssafy.lasttable.data.remote.model.LoginRequest(
                                        userId = id,
                                        pwd = password
                                    )
                                    val response = userRepository.login(request)

                                    if (response.isSuccessful && response.body() != null) {
                                        val user = response.body()!!

                                        // ✅ 서버에서 준 accessToken을 'jwt'라는 키로 기기에 저장합니다.
                                        getSharedPreferences("auth", MODE_PRIVATE).edit {
                                            putString("jwt", user.accessToken)
                                            putString("userId", user.userId)
                                            putString("userName", user.name)
                                            apply()
                                        }

                                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                        finish()
                                    } else {
                                        android.widget.Toast.makeText(context, "로그인 실패: 정보를 확인하세요", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("LOGIN_ERROR", "Error: ${e.message}")
                                    android.widget.Toast.makeText(context, "네트워크 에러가 발생했습니다.", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onInquiryClick = {
                            val phoneNumber = "051-789-4321"
                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                data = "tel:$phoneNumber".toUri()
                            }
                            context.startActivity(intent)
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