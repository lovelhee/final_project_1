package com.ssafy.lasttable.ui.shoppingcart

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.data.local.ShoppingCart
import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.model.Menu
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


private const val TAG = "ShoppingCartViewModel_싸피"
private const val PREF_NAME = "shopping_cart_pref"
private const val KEY_CART_ITEMS = "cart_items"

class ShoppingCartViewModel(context: Context) : ViewModel() {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _cartItems = MutableStateFlow<List<ShoppingCart>>(emptyList())
    val cartItems: StateFlow<List<ShoppingCart>> = _cartItems

    init {
        // 앱 시작 시 저장된 장바구니 불러오기
        loadCartFromPrefs()
    }

    fun triggerOrderNotification() {
        val items = _cartItems.value // 현재 장바구니 리스트
        if (items.isEmpty()) return

        // 1. orderInfo 문자열 가공
        val firstItemName = items[0].menu.name
        val orderInfo = if (items.size > 1) {
            "$firstItemName 외 ${items.size - 1}건"
        } else {
            firstItemName
        }

        // 2. 서버 트리거 API 호출
        viewModelScope.launch {
            try {
                val response = RetrofitUtil.fcmService.orderNotification(
                    userId = ApplicationClass.getSavedUserId(),
                    orderInfo = orderInfo
                )
                if (response.isSuccessful) {
                    Log.d("FCM", "알림 요청 성공: $orderInfo")
                }
            } catch (e: Exception) {
                Log.e("FCM", "알림 요청 실패", e)
            }
        }
    }

    /** SharedPreferences에서 장바구니 불러오기 */
    private fun loadCartFromPrefs() {
        val json = prefs.getString(KEY_CART_ITEMS, null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<ShoppingCart>>() {}.type
                val items = gson.fromJson<List<ShoppingCart>>(json, type)
                _cartItems.value = items
                Log.d(TAG, "장바구니 불러오기 성공: ${items.size}개")
            } catch (e: Exception) {
                Log.e(TAG, "장바구니 불러오기 실패", e)
            }
        }
    }

    /** SharedPreferences에 장바구니 저장 */
    private fun saveCartToPrefs() {
        val json = gson.toJson(_cartItems.value)
        prefs.edit().putString(KEY_CART_ITEMS, json).apply()
        Log.d(TAG, "장바구니 저장 완료: ${_cartItems.value.size}개")
    }

    /** 단품 추가 (이미 있으면 수량 증가) */
    fun addItem(menu: Menu, quantity: Int) {
        Log.d(TAG, "addItem: ${menu.name}, 수량: $quantity")
        _cartItems.update { current ->
            val existing = current.find { it.menu.menuId == menu.menuId }

            if (existing != null) {
                current.map {
                    if (it.menu.menuId == menu.menuId) {
                        it.copy(quantity = it.quantity + quantity)
                    } else it
                }
            } else {
                current + ShoppingCart(menu, quantity)
            }
        }
        saveCartToPrefs()
        Log.d(TAG, "현재 장바구니: ${_cartItems.value.size}개")
    }

    /** 수량 변경 */
    fun updateQuantity(menuId: Long, quantity: Int) {
        if (quantity <= 0) {
            removeItem(menuId)
            return
        }

        _cartItems.update { current ->
            current.map {
                if (it.menu.menuId == menuId) {
                    it.copy(quantity = quantity)
                } else it
            }
        }
        saveCartToPrefs()
    }

    /** 아이템 삭제 */
    fun removeItem(menuId: Long) {
        _cartItems.update { current ->
            current.filterNot { it.menu.menuId == menuId }
        }
        saveCartToPrefs()
    }

    /** 장바구니 비우기 */
    fun clearCart() {
        _cartItems.value = emptyList()
        saveCartToPrefs()
    }

    /** 총 금액 */
    fun totalPrice(): Int {
        return _cartItems.value.sumOf {
            it.menu.price * it.quantity
        }
    }
}