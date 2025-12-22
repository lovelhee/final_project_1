package com.ssafy.lasttable.data.remote.model

data class MenuItem(
    val active: Boolean,
    val category: String,
    val img: String,
    val menuId: Int,
    val name: String,
    val price: Int
)