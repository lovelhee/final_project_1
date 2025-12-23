package com.ssafy.lasttable.data.remote

import com.ssafy.lasttable.base.ApplicationClass


class RetrofitUtil {
    companion object{
        val reservationService = ApplicationClass.retrofit.create(ReservationService::class.java)
    }
}
