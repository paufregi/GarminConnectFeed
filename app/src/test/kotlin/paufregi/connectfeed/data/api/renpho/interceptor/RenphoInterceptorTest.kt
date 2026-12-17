package paufregi.connectfeed.data.api.renpho.interceptor

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.utils.RenphoDefaults
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

class RenphoInterceptorTest {

    private lateinit var api: TestApi

    @JvmField @Rule val server = MockServer()

    interface TestApi {
        @GET("/test")
        suspend fun test(): Response<Unit>
    }

    @Before
    fun setup() {
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .client(OkHttpClient.Builder().addInterceptor(RenphoInterceptor()).build())
            .build()
            .create(TestApi::class.java)
    }

    @Test
    fun `Success - headers are added`() = runTest {
        server.enqueue(200)

        val response = api.test()

        assertThat(response.isSuccessful).isTrue()
        val request = server.takeRequest()
        assertThat(request.headers["appVersion"]).isEqualTo(RenphoDefaults.APP_VERSION)
        assertThat(request.headers["platform"]).isEqualTo(RenphoDefaults.PLATFORM)
    }
}
