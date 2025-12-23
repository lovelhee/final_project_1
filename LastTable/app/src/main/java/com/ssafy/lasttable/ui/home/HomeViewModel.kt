package com.ssafy.lasttable.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.lasttable.data.remote.model.ChefSelection
import com.ssafy.lasttable.data.repository.ReservationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "HomeViewModel_싸피"

class HomeViewModel(
    private val repository: ReservationRepository = ReservationRepository()
) : ViewModel() {
    private val _selectionList = MutableStateFlow<List<ChefSelection>>(emptyList())
    val selectionList: StateFlow<List<ChefSelection>> = _selectionList.asStateFlow()

    fun getSelectionList() {
        viewModelScope.launch {
            repository.getSelectionList()
                .onSuccess {
                    Log.d(TAG, "getSelectionList: $it")
                    _selectionList.value = it
                }
                .onFailure {
                    _selectionList.value = emptyList()
                }
        }
    }
}