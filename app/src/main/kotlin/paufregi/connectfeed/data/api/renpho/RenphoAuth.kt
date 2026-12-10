package paufregi.connectfeed.data.api.renpho

import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.models.RenphoResponse
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface RenphoAuth {

    @POST("renpho-aggregation/user/login")
    suspend fun login(@Body request: LoginRequestDto): Response<RenphoResponse<LoginResponseDto>>

    @POST("RenphoHealth/app/sync/getTokenTime")
    suspend fun getTokenTime(
        @Header("token") token: String,
        @Header("userId") userId: Long,
        @Body request: EmptyRequestDto = EmptyRequestDto,
    ): Response<RenphoResponse<TokenTimeDto>>

    companion object {
        const val BASE_URL = "https://cloud.renpho.com/"
        const val APP_VERSION = "6.6.0-GarminSync"
        const val PLATFORM = "android-GarminSync"

        fun client(interceptor: EncryptionInterceptor, url: String): RenphoAuth =
            RenphoClient.retrofit(interceptor, url).create(RenphoAuth::class.java)
    }
}
