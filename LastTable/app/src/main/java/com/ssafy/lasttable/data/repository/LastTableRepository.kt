package com.ssafy.lasttable.data.repository

import com.ssafy.lasttable.data.remote.RetrofitUtil
import com.ssafy.lasttable.data.remote.model.ChefSelection
import com.ssafy.lasttable.data.remote.model.LastTable
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.data.remote.model.Reservation
import com.ssafy.lasttable.data.remote.model.ReservationRequest

class LastTableRepository {

    private val service = RetrofitUtil.lastTableService

    suspend fun getAll(): Result<List<LastTable>> =
        runCatching { service.getLastTables() }

    suspend fun getByMenu(menuId: Long): Result<List<LastTable>> =
        runCatching { service.getLastTablesByMenu(menuId) }

    suspend fun getByUser(userId: String): Result<List<LastTable>> =
        runCatching { service.getLastTablesByUser(userId) }

    suspend fun getById(reservationId: Long): Result<LastTable> =
        runCatching { service.getLastTablesById(reservationId) }
}
