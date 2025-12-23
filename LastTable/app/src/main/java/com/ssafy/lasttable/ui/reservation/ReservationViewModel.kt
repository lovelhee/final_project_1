package com.ssafy.lasttable.ui.reservation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.lasttable.data.remote.model.ClaimRequest
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.data.remote.model.Reservation
import com.ssafy.lasttable.data.remote.model.ReservationRequest
import com.ssafy.lasttable.data.repository.ReservationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "ReservationViewModel_싸피"

class ReservationViewModel(
    private val repository: ReservationRepository = ReservationRepository()
) : ViewModel() {

    private val _menu = MutableStateFlow(Menu())
    val menu: StateFlow<Menu> = _menu.asStateFlow()

    private val _menuList = MutableStateFlow<List<Menu>>(emptyList())
    val menuList: StateFlow<List<Menu>> = _menuList.asStateFlow()

    private val _availableTimes = MutableStateFlow<List<String>>(emptyList())
    val availableTimes: StateFlow<List<String>> = _availableTimes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _lastTables = MutableStateFlow<List<Reservation>>(emptyList())
    val lastTables: StateFlow<List<Reservation>> = _lastTables


    fun getMenu(id: Long) {
        viewModelScope.launch {
            repository.getMenu(id)
                .onSuccess {
                    _menu.value = it
                    Log.d(TAG, "getMenu: 메뉴 조회 성공 - ${it.name}")
                }
                .onFailure { e ->
                    _menu.value = Menu()
                    Log.e(TAG, "getMenu: 메뉴 조회 실패", e)
                }
        }
    }

    fun getMenuList() {
        viewModelScope.launch {
            repository.getMenuList()
                .onSuccess {
                    _menuList.value = it
                    Log.d(TAG, "getMenuList: 메뉴 리스트 조회 성공 - ${it.size}개")
                }
                .onFailure { e ->
                    _menuList.value = emptyList()
                    Log.e(TAG, "getMenuList: 메뉴 리스트 조회 실패", e)
                }
        }
    }

    fun fetchAvailableTimes(menuId: Long, date: String) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d(TAG, "fetchAvailableTimes: 예약 가능 시간 조회 시작 - menuId: $menuId, date: $date")

            repository.getAvailableTimes(menuId, date)
                .onSuccess { times ->
                    _availableTimes.value = times
                    _error.value = null
                    Log.d(TAG, "fetchAvailableTimes: 예약 가능 시간 조회 성공 - ${times.size}개: $times")
                }
                .onFailure { e ->
                    _availableTimes.value = emptyList()
                    _error.value = e.message
                    Log.e(TAG, "fetchAvailableTimes: 예약 가능 시간 조회 실패", e)
                }

            _isLoading.value = false
        }
    }

    fun createReservation(
        request: ReservationRequest,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d(TAG, "createReservation: 예약 요청 시작 - $request")

            repository.createReservation(request)
                .onSuccess { reservation ->
                    _isLoading.value = false
                    Log.d(
                        TAG,
                        "createReservation: 예약 성공 - reservationId: ${reservation.reservationId}"
                    )
                    onSuccess()
                }
                .onFailure { e ->
                    _isLoading.value = false
                    val errorMessage = e.message ?: "알 수 없는 오류가 발생했습니다"
                    Log.e(TAG, "createReservation: 예약 실패 - $errorMessage", e)

                    // 에러 메시지 파싱하여 사용자 친화적으로 변환
                    val userMessage = when {
                        errorMessage.contains("already reserved", ignoreCase = true) ||
                                errorMessage.contains("이미 예약", ignoreCase = true) ->
                            "해당 시간은 이미 예약되었습니다"

                        errorMessage.contains("timeout", ignoreCase = true) ->
                            "서버 응답 시간이 초과되었습니다"

                        errorMessage.contains("network", ignoreCase = true) ->
                            "네트워크 연결을 확인해주세요"

                        else -> errorMessage
                    }

                    onError(userMessage)
                }
        }
    }

    fun claimReservation(
        reservationId: Long,
        userId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.claimReservation(
                    reservationId,
                    ClaimRequest(userId)
                )

                // 성공 시 리스트에서 제거
                _lastTables.value =
                    _lastTables.value.filterNot { it.reservationId == reservationId }

                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "예약에 실패했습니다")
            }
        }
    }
}

