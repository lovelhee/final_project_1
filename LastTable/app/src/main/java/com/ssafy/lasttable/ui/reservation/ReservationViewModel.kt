package com.ssafy.lasttable.ui.reservation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.lasttable.data.remote.model.MenuItem
import com.ssafy.lasttable.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReservationViewModel(
    private val repository: MenuRepository = MenuRepository()
) : ViewModel() {
    private val _menuList = MutableStateFlow<List<MenuItem>>(emptyList())
    val menuList: StateFlow<List<MenuItem>> = _menuList.asStateFlow()

    fun getMenuList() {
        viewModelScope.launch {
            repository.getMenuList()
                .onSuccess {
                    _menuList.value = it
                }
                .onFailure {
                    _menuList.value = emptyList()
                }
        }
    }
}