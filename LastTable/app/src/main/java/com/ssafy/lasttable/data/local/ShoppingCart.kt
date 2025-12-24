package com.ssafy.lasttable.data.local

import com.ssafy.lasttable.data.remote.model.Menu

data class ShoppingCart(
    val menu: Menu,
    val quantity: Int
)