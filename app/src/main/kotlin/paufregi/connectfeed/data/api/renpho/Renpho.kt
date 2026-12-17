package paufregi.connectfeed.data.api.renpho

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import paufregi.connectfeed.data.api.renpho.interceptor.AuthInterceptor
import paufregi.connectfeed.data.api.renpho.interceptor.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.interceptor.RenphoInterceptor
import paufregi.connectfeed.data.api.renpho.models.DeviceInfoDto
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

interface Renpho {
    @POST("renpho-aggregation/device/count")
    suspend fun getDeviceInfo(): Response<DeviceInfoDto>

    @POST("RenphoHealth/centerUser/queryFamilyMemberList")
    suspend fun queryFamilyMembers(
        @Body request: EmptyRequestDto = EmptyRequestDto,
    ): Response<List<UserDto>>

    companion object {
        const val BASE_URL = "https://cloud.renpho.com/"

        fun client(
            renphoInterceptor: RenphoInterceptor,
            authInterceptor: AuthInterceptor,
            encryptionInterceptor: EncryptionInterceptor,
            url: String,
        ): Renpho {
            val json = Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            }

            return Retrofit.Builder()
                .baseUrl(url)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .client(
                    OkHttpClient.Builder()
                        .addInterceptor(renphoInterceptor)
                        .addInterceptor(authInterceptor)
                        .addInterceptor(encryptionInterceptor)
                        .build()
                )
                .build()
                .create(Renpho::class.java)
        }
    }
}
