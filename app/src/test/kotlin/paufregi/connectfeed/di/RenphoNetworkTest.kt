package paufregi.connectfeed.di

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import io.mockk.mockk
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.Renpho
import paufregi.connectfeed.data.api.renpho.RenphoAuth
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.RenphoAuth.Companion.APP_VERSION
import paufregi.connectfeed.data.api.renpho.RenphoAuth.Companion.PLATFORM
import paufregi.connectfeed.data.api.renpho.decryptRequest
import paufregi.connectfeed.data.api.renpho.encryptedResponse
import paufregi.connectfeed.data.api.renpho.testInterceptor
import paufregi.connectfeed.data.datastore.AuthStore
import paufregi.connectfeed.data.repository.AuthRepository
import paufregi.connectfeed.data.repository.RenphoRepository
import javax.inject.Inject
import javax.inject.Provider

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class)
class RenphoNetworkTest {
    @get:Rule val hiltRule = HiltAndroidRule(this)
    @get:Rule val server = MockServer()

    @Inject lateinit var renpho: Provider<Renpho>
    @Inject lateinit var auth: Provider<RenphoAuth>
    @Inject lateinit var interceptor: Provider<EncryptionInterceptor>
    @Inject lateinit var authRepository: Provider<AuthRepository>
    @Inject lateinit var renphoRepository: Provider<RenphoRepository>
    @Inject lateinit var store: AuthStore

    @Test
    fun `Both clients and encryption interceptor resolve as singletons with test configuration`() {
        hiltRule.inject()

        assertThat(renpho.get()).isSameInstanceAs(renpho.get())
        assertThat(auth.get()).isSameInstanceAs(auth.get())
        assertThat(interceptor.get()).isSameInstanceAs(interceptor.get())
        assertThat(authRepository.get()).isSameInstanceAs(authRepository.get())
        assertThat(renphoRepository.get()).isSameInstanceAs(renphoRepository.get())
    }

    @Test
    fun `Login persists a session used for subsequent latest scale measurement requests`() = runTest {
        hiltRule.inject()
        val url = server.url("/").toString()
        val authApi = RenphoAuth.client(testInterceptor(), url)
        val dataApi = Renpho.client(testInterceptor(), url)
        val auth = AuthRepository(mockk(), mockk(), mockk(), store, { authApi }, APP_VERSION, PLATFORM)
        val data = RenphoRepository(dataApi, auth)
        server.enqueue(body = encryptedResponse("""{"login":{"id":123,"token":"session"}}"""))
        server.enqueue(body = encryptedResponse(
            """{"userId":123,"issAt":1700000000000,"expAt":9223372036854775807}"""
        ))
        server.enqueue(body = encryptedResponse(
            """{"scale":[{"userIds":[123],"count":1,"tableName":"scale"}]}"""
        ))
        server.enqueue(body = encryptedResponse(
            """[{"timeStamp":1700000000,"weight":72.3,"weightUnit":1,"bodyfat":20.1}]"""
        ))

        try {
            val session = auth.renphoLogin("test@example.com", "password").getOrThrow()
            assertThat(store.renphoToken.first()).isEqualTo(session)

            val result = requireNotNull(data.getLatestWeight().getOrThrow())
            assertThat(result.weight).isEqualTo(72.3)
            assertThat(result.bodyFat).isEqualTo(20.1)
            assertThat(result.weightUnit).isEqualTo(1)

            assertThat(server.takeRequest().url.encodedPath).isEqualTo("/renpho-aggregation/user/login")
            assertThat(server.takeRequest().url.encodedPath).isEqualTo("/RenphoHealth/app/sync/getTokenTime")
            val scaleRequest = server.takeRequest()
            assertThat(scaleRequest.headers["token"]).isEqualTo(session.token)
            assertThat(scaleRequest.headers["userId"]).isEqualTo("123")
            val measurementRequest = server.takeRequest()
            assertThat(measurementRequest.headers["token"]).isEqualTo(session.token)
            assertThat(decryptRequest(requireNotNull(measurementRequest.body).utf8()))
                .contains("\"userIds\":[\"123\"]")
        } finally {
            store.clearRenphoToken()
        }
    }
}
