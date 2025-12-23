package com.ssafy.lasttable.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.lasttable.data.remote.model.UserRequest
import com.ssafy.lasttable.data.repository.UserRepository
import kotlinx.coroutines.launch

class SignUpViewModel(private val userRepository: UserRepository) : ViewModel() {

    // 이메일 중복 체크
    suspend fun checkEmailDuplicate(email: String): Boolean {
        return try {
            val response = userRepository.getAllUsers()
            if (response.isSuccessful) {
                response.body()?.any { it.userId == email } ?: false
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // 회원가입 전송 (onFailure 매개변수 추가됨)
    fun submitSignUp(user: UserRequest, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = userRepository.signUp(user)
                android.util.Log.d("SignUp", "응답 코드: ${response.code()}")
                android.util.Log.d("SignUp", "응답 메시지: ${response.message()}")

                if (response.isSuccessful) {
                    android.util.Log.d("SignUp", "서버 통신 성공!")
                    onSuccess() // 성공 시 호출
                } else {
                    // 서버 에러(500 중복 등) 발생 시 호출
                    android.util.Log.e("SignUp", "서버 통신 실패 (에러바디): ${response.errorBody()?.string()}")
                    onFailure("가입 실패: 이미 등록된 정보이거나 서버 오류입니다.")
                }
            } catch (e: Exception) {
                android.util.Log.e("SignUp", "네트워크 예외 발생", e)
                onFailure("네트워크 연결 실패 (서버 .98 확인 필요)")
            }
        }
    }
}