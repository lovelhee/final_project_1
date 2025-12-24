package com.ssafy.lasttable.navigation

object Routes {
    const val HOME = "home"
    const val RESERVATION = "reservation"
    const val MENU_DETAIL = "menu_detail"

    const val CHATBOT = "chatbot"
    const val MY = "my"

    const val LAST_TABLE = "last_table"
    const val LAST_TABLE_WITH_ID = "last_table/{reservationId}"
    fun lastTableWithId(reservationId: Long) = "last_table/$reservationId"

    const val SHOPPING_CART = "shopping_cart"

    const val NOTIFICATION = "notification"
}