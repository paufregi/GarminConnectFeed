package paufregi.connectfeed.data.datastore

import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import paufregi.connectfeed.core.models.User
import javax.inject.Inject
import kotlin.time.Instant
import paufregi.connectfeed.data.api.garmin.models.AuthTokenDto as GarminAuthToken
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto as RenphoAuthToken
import paufregi.connectfeed.data.api.strava.models.AuthTokenDto as StravaAuthToken

@HiltAndroidTest
@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class)
class AuthStoreTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var dataStore: AuthStore

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @After
    fun tearDown(): Unit = runBlocking {
        dataStore.clear()
    }

    @Test
    fun `Save retrieve and clear User`() = runTest {
        val user1 = User(1, "Paul", "url_1")
        val user2 = User(2, "Francis", "url_2")

        dataStore.user.test {
            assertThat(awaitItem()).isNull()
            dataStore.saveUser(user1)
            assertThat(awaitItem()).isEqualTo(user1)
            dataStore.saveUser(user2)
            assertThat(awaitItem()).isEqualTo(user2)
            dataStore.clear()
            assertThat(awaitItem()).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Save retrieve and clear Renpho user`() = runTest {
        val user1 = 1L
        val user2 = 2L

        dataStore.renphoUser.test {
            assertThat(awaitItem()).isNull()
            dataStore.saveRenphoUser(user1)
            assertThat(awaitItem()).isEqualTo(user1)
            dataStore.saveRenphoUser(user2)
            assertThat(awaitItem()).isEqualTo(user2)
            dataStore.clear()
            assertThat(awaitItem()).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Save retrieve and clear Garmin token`() = runTest {
        val token1 = GarminAuthToken(
            accessToken = "GARMIN_ACCESS_1",
            expiresIn = 3600,
            refreshToken = "GARMIN_REFRESH_1",
            refreshTokenExpiresIn = 7200,
        )
        val token2 = GarminAuthToken(
            accessToken = "GARMIN_ACCESS_2",
            expiresIn = 3601,
            refreshToken = "GARMIN_REFRESH_2",
            refreshTokenExpiresIn = 7201,
        )

        dataStore.garminToken.test {
            assertThat(awaitItem()).isNull()
            dataStore.saveGarminToken(token1)
            assertThat(awaitItem()).isEqualTo(token1)
            dataStore.saveGarminToken(token2)
            assertThat(awaitItem()).isEqualTo(token2)
            dataStore.clear()
            assertThat(awaitItem()).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Save retrieve and clear Strava token`() = runTest {
        val token1 = StravaAuthToken(
            accessToken = "STRAVA_ACCESS_1",
            refreshToken = "STRAVA_REFRESH_1",
            expiresAt = Instant.parse("2025-01-01T01:00:00Z")
        )
        val token2 = StravaAuthToken(
            accessToken = "STRAVA_ACCESS_2",
            refreshToken = "STRAVA_REFRESH_2",
            expiresAt = Instant.parse("2025-01-02T01:00:00Z")
        )

        dataStore.stravaToken.test {
            assertThat(awaitItem()).isNull()
            dataStore.saveStravaToken(token1)
            assertThat(awaitItem()).isEqualTo(token1)
            dataStore.saveStravaToken(token2)
            assertThat(awaitItem()).isEqualTo(token2)
            dataStore.clearStravaToken()
            assertThat(awaitItem()).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Save retrieve and clear Renpho token`() = runTest {
        val token1 = RenphoAuthToken(
            userId = 101,
            token = "RENPHO_TOKEN_1",
            issuedAt = Instant.parse("2025-01-01T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-01T02:00:00Z"),
        )
        val token2 = RenphoAuthToken(
            userId = 102,
            token = "RENPHO_TOKEN_2",
            issuedAt = Instant.parse("2025-01-02T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-02T02:00:00Z"),
        )

        dataStore.renphoToken.test {
            assertThat(awaitItem()).isNull()
            dataStore.saveRenphoToken(token1)
            assertThat(awaitItem()).isEqualTo(token1)
            dataStore.saveRenphoToken(token2)
            assertThat(awaitItem()).isEqualTo(token2)
            dataStore.clearRenpho()
            assertThat(awaitItem()).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Clear all`() = runTest {
        val user = User(1, "Paul", "url")
        val garminToken = GarminAuthToken(
            accessToken = "GARMIN_ACCESS",
            expiresIn = 3600,
            refreshToken = "GARMIN_REFRESH",
            refreshTokenExpiresIn = 7200,
        )
        val stravaToken = StravaAuthToken(
            accessToken = "STRAVA_ACCESS",
            refreshToken = "STRAVA_REFRESH",
            expiresAt = Instant.parse("2025-01-03T01:00:00Z")
        )
        val renphoToken = RenphoAuthToken(
            userId = 103,
            token = "RENPHO_TOKEN",
            issuedAt = Instant.parse("2025-01-03T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-03T02:00:00Z"),
        )

        dataStore.saveUser(user)
        dataStore.saveGarminToken(garminToken)
        dataStore.saveStravaToken(stravaToken)
        dataStore.saveRenphoToken(renphoToken)
        dataStore.clear()

        assertThat(dataStore.user.first()).isNull()
        assertThat(dataStore.garminToken.first()).isNull()
        assertThat(dataStore.stravaToken.first()).isNull()
        assertThat(dataStore.renphoToken.first()).isNull()
    }

    @Test
    fun `Clear Strava only`() = runTest {
        val user = User(1, "Paul", "url")
        val garminToken = GarminAuthToken(
            accessToken = "GARMIN_ACCESS",
            expiresIn = 3600,
            refreshToken = "GARMIN_REFRESH",
            refreshTokenExpiresIn = 7200,
        )
        val stravaToken = StravaAuthToken(
            accessToken = "STRAVA_ACCESS",
            refreshToken = "STRAVA_REFRESH",
            expiresAt = Instant.parse("2025-01-03T01:00:00Z")
        )
        val renphoToken = RenphoAuthToken(
            userId = 104,
            token = "RENPHO_TOKEN",
            issuedAt = Instant.parse("2025-01-03T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-03T02:00:00Z"),
        )

        dataStore.saveUser(user)
        dataStore.saveGarminToken(garminToken)
        dataStore.saveStravaToken(stravaToken)
        dataStore.saveRenphoToken(renphoToken)
        dataStore.clearStravaToken()

        assertThat(dataStore.user.first()).isEqualTo(user)
        assertThat(dataStore.garminToken.first()).isEqualTo(garminToken)
        assertThat(dataStore.stravaToken.first()).isNull()
        assertThat(dataStore.renphoToken.first()).isEqualTo(renphoToken)
    }

    @Test
    fun `Clear Renpho only`() = runTest {
        val user = User(1, "Paul", "url")
        val garminToken = GarminAuthToken(
            accessToken = "GARMIN_ACCESS",
            expiresIn = 3600,
            refreshToken = "GARMIN_REFRESH",
            refreshTokenExpiresIn = 7200,
        )
        val stravaToken = StravaAuthToken(
            accessToken = "STRAVA_ACCESS",
            refreshToken = "STRAVA_REFRESH",
            expiresAt = Instant.parse("2025-01-03T01:00:00Z")
        )
        val renphoToken = RenphoAuthToken(
            userId = 105,
            token = "RENPHO_TOKEN",
            issuedAt = Instant.parse("2025-01-03T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-03T02:00:00Z"),
        )

        dataStore.saveUser(user)
        dataStore.saveGarminToken(garminToken)
        dataStore.saveStravaToken(stravaToken)
        dataStore.saveRenphoToken(renphoToken)
        dataStore.clearRenpho()

        assertThat(dataStore.user.first()).isEqualTo(user)
        assertThat(dataStore.garminToken.first()).isEqualTo(garminToken)
        assertThat(dataStore.stravaToken.first()).isEqualTo(stravaToken)
        assertThat(dataStore.renphoToken.first()).isNull()
    }
}