package com.ssafy.lasttable.ui.login

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.material3.AlertDialogDefaults.containerColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.ssafy.lasttable.data.remote.model.UserRequest
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onBack: () -> Unit = {},
    viewModel: SignUpViewModel,
    onSignUpComplete: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var emailStatus by remember { mutableStateOf("None") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val isPasswordValid = password.length >= 6

    val showPassword = email.isNotEmpty() && emailStatus == "Valid"
    val showName = showPassword && isPasswordValid
    val showPhone = showName && name.isNotEmpty()

    val currentStep = when {
        showPhone && phone.isNotEmpty() -> 4
        showName && name.isNotEmpty() -> 3
        showPassword && password.isNotEmpty() -> 2
        else -> 1
    }
    val progress by animateFloatAsState(targetValue = currentStep / 4f)

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = { Text("회원 가입", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                    actions = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, "닫기") } },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.White
                    )
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = MainBrown, trackColor = Color.LightGray
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp).animateContentSize()
        ) {
            SignUpTextField(
                label = "가입을 위해\n이메일을 입력해주세요.",
                value = email,
                onValueChange = {
                    val trimmedValue = it.trim()
                    email = trimmedValue
                    scope.launch {
                        val isDup = viewModel.checkEmailDuplicate(trimmedValue)
                        emailStatus = if (isDup) "Invalid"
                        else if (trimmedValue.contains("@") && trimmedValue.contains(".")) "Valid"
                        else "None"
                    }
                },
                placeholder = "이메일",
                isError = emailStatus == "Invalid",
                errorText = when(emailStatus) {
                    "Invalid" -> "이미 사용 중인 이메일입니다."
                    "Valid" -> "사용 가능한 이메일입니다."
                    else -> null
                }
            )

            if (showPassword || password.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                SignUpTextField(
                    label = "비밀번호를 입력해주세요.",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "비밀번호 (6자 이상)",
                    isPassword = true,
                    isError = password.isNotEmpty() && !isPasswordValid,
                    errorText = if (password.isNotEmpty() && !isPasswordValid) "비밀번호는 6자리 이상이어야 합니다." else null,
                    keyboardType = KeyboardType.Password
                )
            }

            if (showName) {
                Spacer(Modifier.height(24.dp))
                SignUpTextField(label = "이름을 입력해주세요.", value = name, onValueChange = { name = it }, placeholder = "이름")
            }

            if (showPhone) {
                Spacer(Modifier.height(24.dp))
                SignUpTextField(label = "전화번호를 입력해주세요.", value = phone, onValueChange = { phone = it }, placeholder = "전화번호", keyboardType = KeyboardType.Phone)
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.submitSignUp(
                        UserRequest(email, password, name, phone),
                        onSuccess = { onSignUpComplete() },
                        onFailure = { msg ->
                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                enabled = showPhone && phone.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MainBrown)
            ) {
                Text("가입 완료", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SignUpTextField(
    label: String, value: String, onValueChange: (String) -> Unit, placeholder: String,
    isError: Boolean = false, errorText: String? = null, isPassword: Boolean = false, keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder) },
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) { Icon(Icons.Default.Close, "지우기", Modifier.size(20.dp)) }
                }
            },
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            isError = isError,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MainBrown,
                focusedLabelColor = MainBrown,
                unfocusedBorderColor = Color.LightGray,
                errorBorderColor = Color.Red
            )
        )
        if (errorText != null && value.isNotEmpty()) {
            Text(
                text = errorText,
                color = if (isError) Color.Red else Color(0xFF4CAF50),
                fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}