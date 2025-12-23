package com.ssafy.lasttable.data.remote

import com.ssafy.lasttable.data.remote.model.ChefSelection
import com.ssafy.lasttable.data.remote.model.ClaimRequest
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.data.remote.model.Reservation
import com.ssafy.lasttable.data.remote.model.ReservationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ReservationService {

    // 오늘의 셰프 셀렉션 반환
    @GET("api/selection")
    suspend fun getSelectionList(): List<ChefSelection>

    // 메뉴 반환 (추천/런치/디너/단품)
    @GET("api/menus")
    suspend fun getMenuList(): List<Menu>

    // 메뉴 조회
    @GET("api/menus/{menuId}")
    suspend fun getMenu(@Path("menuId") id: Long): Menu

    @GET("api/reservation/available-times")
    suspend fun getAvailableTimes(
        @Query("date") date: String,
        @Query("menuId") menuId: Long
    ): List<String>

    @GET("api/reservation")
    suspend fun getAllReservations(): List<Reservation>

    @POST("api/reservation")
    suspend fun createReservation(
        @Body reservation: ReservationRequest
    ): Reservation

    @POST("api/reservation/{reservationId}/cancel")
    suspend fun cancelReservation(
        @Path("reservationId") reservationId: Long,
        @Body cancelRequest: Reservation
    ): Reservation

    @POST("/api/reservation/{reservationId}/claim")
    suspend fun claimReservation(
        @Path("reservationId") reservationId: Long,
        @Body request: ClaimRequest
    ): Reservation

    @GET("api/reservation/user/{userId}")
    suspend fun getReservationsByUserId(
        @Path("userId") userId: String
    ): Response<List<Reservation>>

    @GET("api/reservation/last-table")
    suspend fun getLastTable(): List<Reservation>

}
