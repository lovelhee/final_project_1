package com.ssafy.lasttable.data.remote.model

data class LastTable(
    val reservationId: Long,
    val reservedAt: String,
    val peopleCount: Int,
    val depositAmount: Int,

    val menuId: Long,
    val menuName: String,
    val menuPrice: Int,
    val menuImg: String,
    val menuDescription: String

) {
    constructor() : this(
        reservationId = 0L,
        reservedAt = "",
        peopleCount = 0,
        depositAmount = 0,
        menuId = 0L,
        menuName = "",
        menuPrice = 0,
        menuImg = "",
        menuDescription = ""
    )

}
