package com.ssafy.lasttable.data.remote

import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.base.ApplicationClass.Companion.retrofit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory


class RetrofitUtil {
    companion object {
        private val retrofit: Retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.32.98:9987/")
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val reservationService: ReservationService = retrofit.create(ReservationService::class.java)
        val userService: UserService = retrofit.create(UserService::class.java)
    }
}