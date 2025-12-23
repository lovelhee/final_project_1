package com.ssafy.lasttable.data.remote.model

data class Reservation(
    val reservationId: Long,
    val userId: String,
    val menuId: Long,
    val status: String,
    val reservedAt: String,
    val canceledAt: String?,
    val depositAmount: Int,
    val createdAt: String,
    val peopleCount: Int
)