package com.ssafy.lasttable.data.remote.model

data class ReservationRequest(
    val userId: String,
    val menuId: Long,
    val reservedAt: String,
    val depositAmount: Int,
    val peopleCount: Int
)