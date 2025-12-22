package com.ssafy.lasttable.data.repository

import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.model.ChefSelection
import com.ssafy.lasttable.data.remote.model.Menu

class MenuRepository {
    suspend fun getMenuList(): Result<List<Menu>> {
        return runCatching {
            RetrofitUtil.menuService.getMenuList()
        }
    }

    suspend fun getMenu(id: Long): Result<Menu> {
        return runCatching {
            RetrofitUtil.menuService.getMenu(id)
        }
    }

    suspend fun getSelectionList(): Result<List<ChefSelection>> {
        return runCatching {
            RetrofitUtil.menuService.getSelectionList()
        }
    }
}