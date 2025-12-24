package com.ssafy.lasttable.ui.lasttable

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.lasttable.data.remote.model.LastTable
import com.ssafy.lasttable.data.repository.LastTableRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private const val TAG = "LastTableViewModel_싸피"

@RequiresApi(Build.VERSION_CODES.O)
class LastTableViewModel(
    private val repository: LastTableRepository = LastTableRepository()
) : ViewModel() {
    private val _lastTables = MutableStateFlow<List<LastTableUiModel>>(emptyList())
    val lastTables: StateFlow<List<LastTableUiModel>> = _lastTables

    private val _lastTable = MutableStateFlow(LastTableUiModel())
    val lastTable: StateFlow<LastTableUiModel> = _lastTable

    fun loadLastTables() {
        viewModelScope.launch {
            repository.getAll()
                .onSuccess { list ->
                    _lastTables.value = list.map { it.toUiModel() }
                }
                .onFailure {
                    _lastTables.value = emptyList()
                }
        }
    }

    fun loadLastTablesByMenu(menuId: Long) {
        viewModelScope.launch {
            repository.getByMenu(menuId)
                .onSuccess { list ->
                    Log.d(TAG, "loadLastTablesByMenu: $list")
                    _lastTables.value = list.map { it.toUiModel() }
                }
                .onFailure {
                    _lastTables.value = emptyList()
                }
        }
    }

    fun loadLastTablesById(reservationId: Long) {
        viewModelScope.launch {
            repository.getById(reservationId)
                .onSuccess {
                    Log.d(TAG, "loadLastTablesById: $it")
                    _lastTable.value = it.toUiModel()
                }
                .onFailure {
                    _lastTable.value = LastTableUiModel()
                }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun LastTable.toUiModel(): LastTableUiModel {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    val reservedDateTime = LocalDateTime.parse(reservedAt, formatter)

    val today = LocalDate.now()
    val dDay = ChronoUnit.DAYS.between(today, reservedDateTime.toLocalDate())

    return LastTableUiModel(
        reservationId = reservationId,
        menuName = menuName,
        menuDescription = menuDescription,
        menuImg = menuImg,
        menuPrice = menuPrice,
        depositAmount = depositAmount,
        reservedAt = reservedAt,
        dDayText = if (dDay >= 0) "D-$dDay" else "마감",
        dateText = reservedDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
        timeText = reservedDateTime.format(DateTimeFormatter.ofPattern("HH:mm")),
        peopleText = "${peopleCount}명"
    )
}


data class LastTableUiModel(
    val reservationId: Long,
    val menuName: String,
    val menuDescription: String,
    val menuImg: String,
    val menuPrice: Int,
    val depositAmount: Int,
    val reservedAt: String,
    val dDayText: String,     // "D-2"
    val dateText: String,     // "2024-12-25"
    val timeText: String,     // "11:30"
    val peopleText: String    // "3명"
) {
    constructor() : this(
        reservationId = -1,
        menuName = "",
        menuDescription = "",
        menuImg = "",
        menuPrice = 0,
        depositAmount = 0,
        reservedAt = "",
        dDayText = "",
        dateText = "",
        timeText = "",
        peopleText = ""
    )
}