package com.ssafy.lasttable.data.remote

import com.ssafy.lasttable.data.remote.model.LoginRequest
import com.ssafy.lasttable.data.remote.model.UserRequest
import com.ssafy.lasttable.data.remote.model.UserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface UserService {
    @POST("/api/users") // 회원가입 API
    suspend fun signUp(@Body user: UserRequest): Response<String>

    @GET("/api/users") // 전체 유저 조회(중복 체크용)
    suspend fun getAllUsers(): Response<List<UserResponse>>

    @POST("/api/users/login")
    suspend fun login(@Body user: LoginRequest): Response<UserResponse>

    @PUT("/api/users/{userId}/name")
    suspend fun updateUserName(
        @retrofit2.http.Path("userId") userId: String,
        @Body body: Map<String, String>
    ): Response<String>
}