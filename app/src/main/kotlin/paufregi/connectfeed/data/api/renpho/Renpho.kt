package paufregi.connectfeed.data.api.renpho

import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.models.BodyScaleDto
import paufregi.connectfeed.data.api.renpho.models.DeviceInfoDto
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.MeasurementRequestDto
import paufregi.connectfeed.data.api.renpho.models.RenphoResponse
import paufregi.connectfeed.data.api.renpho.models.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface Renpho {

    @POST("renpho-aggregation/device/count")
    suspend fun getDeviceInfo(
        @Header("token") token: String,
        @Header("userId") userId: Long,
    ): Response<RenphoResponse<DeviceInfoDto>>

    @POST("RenphoHealth/centerUser/queryFamilyMemberList")
    suspend fun getFamilyMembers(
        @Header("token") token: String,
        @Header("userId") userId: Long,
        @Body request: EmptyRequestDto = EmptyRequestDto,
    ): Response<RenphoResponse<List<UserDto>>>

    @POST("RenphoHealth/scale/queryAllMeasureDataList")
    suspend fun getMeasurements(
        @Header("token") token: String,
        @Header("userId") userId: Long,
        @Body request: MeasurementRequestDto,
    ): Response<RenphoResponse<List<BodyScaleDto>>>

    companion object {
        const val BASE_URL = RenphoAuth.BASE_URL

        fun client(interceptor: EncryptionInterceptor, url: String): Renpho =
            RenphoClient.retrofit(interceptor, url).create(Renpho::class.java)
    }
}
