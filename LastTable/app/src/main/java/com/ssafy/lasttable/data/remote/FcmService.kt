package com.ssafy.lasttable.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface FcmService {
    // FCM 토큰 등록/업데이트
    @POST("/api/fcm/token")
    suspend fun updateFcmToken(
        @Body request: FcmTokenRequest
    ): Response<Unit>

    @POST("/api/fcm/order")
    suspend fun orderNotification(
        @Query("userId") userId: String,
        @Query("orderInfo") orderInfo: String
    ): Response<Unit>
}

data class FcmTokenRequest(
    val userId: String,
    val fcmToken: String
)