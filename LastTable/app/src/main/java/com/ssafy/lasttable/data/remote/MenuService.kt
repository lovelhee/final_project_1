package com.ssafy.lasttable.data.remote

import com.ssafy.lasttable.data.remote.model.ChefSelection
import com.ssafy.lasttable.data.remote.model.Menu
import retrofit2.http.GET
import retrofit2.http.Path

interface MenuService {

    // 메뉴 반환 (추천/런치/디너/단품)
    @GET("api/menus")
    suspend fun getMenuList(): List<Menu>

    // 메뉴 조회
    @GET("api/menus/{menuId}")
    suspend fun getMenu(@Path("menuId") id: Long): Menu

    // 오늘의 셰프 셀렉션 반환
    @GET("api/selection")
    suspend fun getSelectionList(): List<ChefSelection>

}
