package com.ssafy.lasttable.data.remote

import com.ssafy.lasttable.base.ApplicationClass


class RetrofitUtil {
    companion object{
        val menuService = ApplicationClass.retrofit.create(MenuService::class.java)
    }
}
