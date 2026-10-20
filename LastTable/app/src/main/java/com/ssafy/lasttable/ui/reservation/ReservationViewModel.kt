package com.ssafy.lasttable.ui.reservation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.lasttable.BuildConfig
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.ChatRequest
import com.ssafy.lasttable.data.remote.GmsOpenAiService
import com.ssafy.lasttable.data.remote.Message
import com.ssafy.lasttable.data.remote.model.ClaimRequest
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.data.remote.model.Reservation
import com.ssafy.lasttable.data.remote.model.ReservationRequest
import com.ssafy.lasttable.data.repository.ReservationRepository
import com.ssafy.lasttable.ui.lasttable.LastTableUiModel
import com.ssafy.lasttable.ui.lasttable.calculateDiscount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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

    private val _aiRecommendation = MutableStateFlow("")
    val aiRecommendation = _aiRecommendation.asStateFlow()

    private val GMS_KEY = BuildConfig.GMS_KEY
    private val gmsRetrofit = Retrofit.Builder()
        .baseUrl("https://gms.ssafy.io/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val gmsService = gmsRetrofit.create(GmsOpenAiService::class.java)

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

                    val userMessage = when {
                        errorMessage.contains("already reserved", ignoreCase = true) ||
                                errorMessage.contains("이미 예약", ignoreCase = true) ->
                            "해당 시간은 이미 예약되었습니다"

                        errorMessage.contains("network", ignoreCase = true) ->
                            "네트워크 연결을 확인해주세요"

                        else -> errorMessage
                    }

                    onError(userMessage)
                }
        }
    }

    // ReservationViewModel.kt 내부
    fun claimReservation(
        item: LastTableUiModel,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // 1. 클라이언트에서 현재 시간 기준 할인율 확정
                val discountRate = calculateDiscount(item.reservedAt)

                // 2. 최종 결제(예약) 금액 계산 (정가 -> 할인가)
                val finalPrice = item.depositAmount * (100 - discountRate) / 100

                // 3. Repository 호출 (할인된 금액 포함)
                repository.claimReservation(
                    item.reservationId,
                    ClaimRequest(
                        userId = ApplicationClass.getSavedUserId(),
                        depositAmount = finalPrice
                    )
                ).onSuccess {
                    // 4. 성공 시 로컬 리스트에서 제거 (변수명 수정: item.reservationId)
                    _lastTables.value = _lastTables.value.filterNot {
                        it.reservationId == item.reservationId
                    }
                    onSuccess()
                }.onFailure { e ->
                    onError(e.message ?: "예약 처리 중 오류가 발생했습니다")
                }

            } catch (e: Exception) {
                onError(e.message ?: "예약에 실패했습니다")
            }
        }
    }

    fun askAiRecommendation(userQuery: String) {
        viewModelScope.launch {
            _aiRecommendation.value = "사장님이 메뉴판을 살펴보는 중입니다..."

            val menuContext = """
            [메뉴 정보]
            1. 런치 A(5만): 광어, 참치, 연어, 방어, 새우
            2. 런치 B(6만): 참다랑어, 전복, 연어2, 광어, 새우
            3. 런치 C(5.5만): 광어, 참치, 연어, 새우, 장어
            4. 디너 A(8만): 참다랑어2, 연어1, 광어1, 방어1, 가리비1, 새우2
            5. 디너 B(8.5만): 광어2, 연어1, 새우2, 장어1
            6. 디너 C(10만): 참다랑어2, 연어2, 장어1, 전복1, 가리비2
            7. 디너 D(9.5만): 참다랑어3, 연어2, 광어2, 전복1, 장어2
            8. 셰프추천코스(9만): 참다랑어2, 연어2, 새우2, 전복1
            9. 특별오마카세(12만): 참다랑어3, 연어3, 전복2, 가리비1, 새우2
            10. 단품: 장어덮밥(2.8만), 연어초밥(2.1만), 참치(1.5만), 광어(1.3만), 새우(1.2만)
        """.trimIndent()

            val messages = listOf(
                Message(
                    "system",
                    "너는 일식집 사장님이야. 마크다운 언어 말고 일반 텍스트로만 말하고 인사나 서론 없이 바로 [추천 메뉴명 / 가격]과 [선택 이유 한 문장]만 답변해줘. 메뉴는 제공된 리스트에서만 골라야 해. \n데이터: $menuContext"
                ),
                Message("user", "조건: $userQuery")
            )

            try {
                val response = gmsService.getRecommendation(
                    auth = "Bearer $GMS_KEY",
                    request = ChatRequest(messages = messages)
                )
                _aiRecommendation.value =
                    response.choices.firstOrNull()?.message?.content ?: "추천 메뉴를 찾지 못했습니다."
            } catch (e: Exception) {
                _aiRecommendation.value = "사장님이 잠시 자리를 비우셨네요. 다시 시도해주세요."
                Log.e(TAG, "AI 호출 실패", e)
            }
        }
    }

    fun clearRecommendation() {
        _aiRecommendation.value = ""
    }
}

