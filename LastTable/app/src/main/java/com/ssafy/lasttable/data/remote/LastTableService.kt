import com.ssafy.lasttable.data.remote.model.LastTable
import retrofit2.http.GET
import retrofit2.http.Path

interface LastTableService {

    // 전체 조회
    @GET("api/lasttable")
    suspend fun getLastTables(): List<LastTable>

    // 메뉴 ID로
    @GET("api/lasttable/menu/{menuId}")
    suspend fun getLastTablesByMenu(
        @Path("menuId") menuId: Long
    ): List<LastTable>

    // 유저 ID로
    @GET("api/lasttable/user/{userId}")
    suspend fun getLastTablesByUser(
        @Path("userId") userId: String
    ): List<LastTable>

    // 유저 ID로
    @GET("api/lasttable/{reservationId}")
    suspend fun getLastTablesById(
        @Path("reservationId") reservationId: Long
    ): LastTable
}
