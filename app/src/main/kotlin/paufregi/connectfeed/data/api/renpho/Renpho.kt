package paufregi.connectfeed.data.api.renpho

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import paufregi.connectfeed.data.api.renpho.models.BodyCompositionScaleCountResponseDto
import paufregi.connectfeed.data.api.renpho.interceptors.AuthInterceptor
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.models.BodyScaleMeasurementDto
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.GetDeviceInfoResponseDto
import paufregi.connectfeed.data.api.renpho.models.QueryMeasurementDataRequestDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

interface Renpho {
    @POST("renpho-aggregation/device/count")
    suspend fun getDeviceInfo(): Response<GetDeviceInfoResponseDto>

    @POST("RenphoHealth/scale/queryAllMeasureDataList")
    suspend fun queryMeasurementData(
        @Body request: QueryMeasurementDataRequestDto,
    ): Response<List<BodyScaleMeasurementDto>>

    @POST("RenphoHealth/centerUser/queryFamilyMemberList")
    suspend fun queryFamilyMembers(
        @Body request: EmptyRequestDto = EmptyRequestDto,
    ): Response<List<UserDto>>

    @POST("RenphoHealth/scale/bodyCompositionScaleCount")
    suspend fun getBodyCompositionScaleCount(
        @Body request: EmptyRequestDto = EmptyRequestDto,
    ): Response<BodyCompositionScaleCountResponseDto>

    @POST("RenphoHealth/scale/queryBodyCompositionMeasureData")
    suspend fun queryBodyCompositionMeasurementData(
        @Body request: QueryMeasurementDataRequestDto,
    ): Response<List<BodyScaleMeasurementDto>>

    @POST("RenphoHealth/scale/uploadMeasureData")
    suspend fun uploadMeasureData(
        @Body request: JsonElement,
    ): Response<JsonElement>

    companion object {
        const val BASE_URL = "https://cloud.renpho.com/"

        fun client(
            url: String,
            authInterceptor: AuthInterceptor,
            encryptionInterceptor: EncryptionInterceptor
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
                        .addInterceptor(authInterceptor)
                        .addInterceptor(encryptionInterceptor)
                        .build()
                )
                .build()
                .create(Renpho::class.java)
        }
    }
}
