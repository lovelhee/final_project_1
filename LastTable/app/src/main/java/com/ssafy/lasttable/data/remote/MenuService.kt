package com.ssafy.lasttable.data.remote

import com.ssafy.lasttable.data.remote.model.ChefSelectionItem
import com.ssafy.lasttable.data.remote.model.MenuItem
import retrofit2.http.GET

interface MenuService {

    // 메뉴 반환 (추천/런치/디너/단품)
    @GET("api/menus")
    suspend fun getMenuList(): List<MenuItem>

    // 오늘의 셰프 셀렉션 반환
    @GET("api/selection")
    suspend fun getSelectionList(): List<ChefSelectionItem>

}
