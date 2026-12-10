package paufregi.connectfeed.data.api.renpho

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

internal object RenphoClient {
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    fun retrofit(interceptor: EncryptionInterceptor, url: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(url)
            .client(OkHttpClient.Builder().addInterceptor(interceptor).build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
