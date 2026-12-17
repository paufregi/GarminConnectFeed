package paufregi.connectfeed.data.api.renpho

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import paufregi.connectfeed.data.api.renpho.interceptor.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.interceptor.RenphoInterceptor
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface RenphoAuth {
    @POST("renpho-aggregation/user/login")
    suspend fun login(
        @Body request: LoginRequestDto,
    ): Response<LoginResponseDto>

    @POST("RenphoHealth/app/sync/getTokenTime")
    suspend fun getTokenTime(
        @Body request: EmptyRequestDto = EmptyRequestDto,
        @Header("token") token: String,
        @Header("userId") userId: Long,
    ): Response<AuthTokenDto>

    companion object {
        const val BASE_URL = "https://cloud.renpho.com/"
        val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

        fun client(
            renphoInterceptor: RenphoInterceptor,
            encryptionInterceptor: EncryptionInterceptor,
            url: String
        ): RenphoAuth =
            Retrofit.Builder()
                .baseUrl(url)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .client(
                    OkHttpClient.Builder()
                        .addInterceptor(renphoInterceptor)
                        .addInterceptor(encryptionInterceptor)
                        .build()
                )
                .build()
                .create(RenphoAuth::class.java)
    }
}
