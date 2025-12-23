package com.ssafy.lasttable.data.remote.model

import com.google.gson.annotations.SerializedName

data class UserRequest(
    @SerializedName("userId") val userId: String,
    @SerializedName("pwd") val pwd: String,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String
)

data class UserResponse(
    val accessToken: String,
    val userId: String,
    val name: String,
    val phone: String
)

data class LoginRequest(
    @SerializedName("userId") val userId: String,
    @SerializedName("pwd") val pwd: String
)