package com.ssafy.lasttable.data.repository

import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.model.ChefSelectionItem
import com.ssafy.lasttable.data.remote.model.MenuItem

class MenuRepository {
    suspend fun getMenuList(): Result<List<MenuItem>> {
        return runCatching {
            RetrofitUtil.menuService.getMenuList()
        }
    }

    suspend fun getSelectionList(): Result<List<ChefSelectionItem>> {
        return runCatching {
            RetrofitUtil.menuService.getSelectionList()
        }
    }
}