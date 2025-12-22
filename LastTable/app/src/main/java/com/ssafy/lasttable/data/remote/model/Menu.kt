package com.ssafy.lasttable.data.remote.model

data class Menu(
    val menuId: Long,
    val name: String,
    val category: String,  // LUNCH, DINNER, SINGLE, RECOMMENDED
    val price: Int,
    val img: String,
    val description: String,  // 짧은 설명
    val longDescription: String,  // 긴 설명
    val sushiPieces: String,  // 초밥 개수 (광어1 참치1 등)
    val isActive: Boolean
){
    // 기본 생성자 추가
    constructor() : this(
        menuId = 0L,
        name = "",
        category = "LUNCH",
        price = 0,
        img = "",
        description = "",
        longDescription = "",
        sushiPieces = "",
        isActive = true
    )
}
