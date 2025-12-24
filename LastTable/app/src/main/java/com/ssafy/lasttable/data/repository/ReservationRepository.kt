package com.ssafy.lasttable.data.repository

import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.model.ChefSelection
import com.ssafy.lasttable.data.remote.model.ClaimRequest
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.data.remote.model.Reservation
import com.ssafy.lasttable.data.remote.model.ReservationRequest

class ReservationRepository {
    suspend fun getMenuList(): Result<List<Menu>> {
        return runCatching {
            RetrofitUtil.reservationService.getMenuList()
        }
    }

    suspend fun getMenu(id: Long): Result<Menu> {
        return runCatching {
            RetrofitUtil.reservationService.getMenu(id)
        }
    }

    suspend fun getSelectionList(): Result<List<ChefSelection>> {
        return runCatching {
            RetrofitUtil.reservationService.getSelectionList()
        }
    }

    suspend fun getAvailableTimes(menuId: Long, date: String): Result<List<String>> {
        return runCatching {
            RetrofitUtil.reservationService.getAvailableTimes(
                date = date,
                menuId = menuId
            )
        }
    }

    suspend fun getAllReservations(): Result<List<Reservation>> {
        return runCatching {
            RetrofitUtil.reservationService.getAllReservations()
        }
    }

    suspend fun createReservation(request: ReservationRequest): Result<Reservation> {
        return runCatching {
            RetrofitUtil.reservationService.createReservation(request)
        }
    }

    suspend fun cancelReservation(
        reservationId: Long,
        reservation: Reservation
    ): Result<Reservation> {
        return runCatching {
            RetrofitUtil.reservationService.cancelReservation(
                reservationId = reservationId,
                cancelRequest = reservation
            )
        }
    }

    // ReservationRepository.kt
    suspend fun claimReservation(
        reservationId: Long,
        request: ClaimRequest // 이미 할인된 금액이 담긴 request
    ): Result<Reservation> =
        runCatching {
            RetrofitUtil.reservationService.claimReservation(
                reservationId,
                request
            )
        }
}