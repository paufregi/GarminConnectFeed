package paufregi.connectfeed.data.repository

import kotlinx.coroutines.flow.first
import paufregi.connectfeed.core.models.User
import paufregi.connectfeed.core.utils.andThen
import paufregi.connectfeed.core.utils.toResult
import paufregi.connectfeed.data.api.garmin.GarminAuth
import paufregi.connectfeed.data.api.garmin.GarminSSO
import paufregi.connectfeed.data.api.garmin.models.Ticket
import paufregi.connectfeed.data.api.renpho.RenphoAuth
import paufregi.connectfeed.data.api.renpho.models.LoginDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.strava.StravaAuth
import paufregi.connectfeed.data.datastore.AuthStore
import paufregi.connectfeed.data.repository.converters.renphoData
import paufregi.connectfeed.data.repository.converters.renphoResult
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Provider
import javax.inject.Singleton
import paufregi.connectfeed.data.api.garmin.models.AuthTokenDto as GarminAuthToken
import paufregi.connectfeed.data.api.strava.models.AuthTokenDto as StravaAuthToken
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto as RenphoAuthToken

@Singleton
class AuthRepository @Inject constructor(
    private val garminSSO: GarminSSO,
    private val garminAuth: GarminAuth,
    private val stravaAuth: StravaAuth,
    private val authStore: AuthStore,
    private val renphoAuth: Provider<RenphoAuth>,
    @param:Named("RenphoAppVersion") private val renphoAppVersion: String,
    @param:Named("RenphoPlatform") private val renphoPlatform: String,
) {
    // GARMIN
    suspend fun garminLogin(
        username: String,
        password: String
    ): Result<Ticket> =
        garminSSO.getCSRF().toResult()
            .andThen { garminSSO.login(username, password, it).toResult() }

    suspend fun exchangeGarminToken(
        ticket: Ticket,
        clientId: String
    ): Result<GarminAuthToken> =
        garminAuth.exchange(GarminAuth.buildBasicAuth(clientId), clientId, ticket.value).toResult()

    suspend fun refreshGarminToken(
        refreshToken: String,
        clientId: String
    ): Result<GarminAuthToken> =
        garminAuth.refresh(GarminAuth.buildBasicAuth(clientId), clientId, refreshToken).toResult()

    fun getUser() = authStore.user
    fun getGarminToken() = authStore.garminToken

    suspend fun saveUser(user: User) = authStore.saveUser(user)
    suspend fun saveGarminToken(token: GarminAuthToken) = authStore.saveGarminToken(token)


    // STRAVA
    suspend fun exchangeStravaToken(clientId: String, clientSecret: String, code: String) =
        stravaAuth.exchange(clientId, clientSecret, code).toResult()

    suspend fun refreshStravaToken(clientId: String, clientSecret: String, refreshToken: String) =
        stravaAuth.refresh(clientId, clientSecret, refreshToken).toResult()

    fun getStravaToken() = authStore.stravaToken

    suspend fun saveStravaToken(token: StravaAuthToken) = authStore.saveStravaToken(token)

    suspend fun clearStravaToken() = authStore.clearStravaToken()

    // RENPHO
    suspend fun renphoLogin(
        username: String,
        password: String,
        areaCode: String = "US",
    ): Result<RenphoAuthToken> = renphoResult {
        require(username.isNotBlank()) { "Renpho username must not be blank" }
        require(password.isNotBlank()) { "Renpho password must not be blank" }
        require(areaCode.isNotBlank()) { "Renpho area code must not be blank" }
        val api = renphoAuth.get()
        val user = api.login(
            LoginRequestDto(
                LoginDto(
                    email = username,
                    password = password,
                    areaCode = areaCode,
                    appRevision = renphoAppVersion,
                    platform = renphoPlatform,
                )
            )
        ).renphoData().login
        val token = requireNotNull(user.token?.takeIf { it.isNotBlank() }) {
            "Renpho login returned no token"
        }
        require(user.id > 0) { "Renpho login returned an invalid user ID" }
        val tokenTime = api.getTokenTime(token, user.id).renphoData()
        require(tokenTime.userId == user.id) { "Renpho token user ID does not match login" }
        val authToken = RenphoAuthToken(
            token = token,
            userId = user.id,
            expiresAt = requireNotNull(tokenTime.expiresAt) { "Renpho token expiry is missing" },
            issuedAt = tokenTime.issuedAt,
        )
        check(!authToken.isExpired()) { "Renpho login returned an expired token" }
        authStore.saveRenphoToken(authToken)
        authToken
    }

    fun getRenphoToken() = authStore.renphoToken

    suspend fun getActiveRenphoToken(): Result<RenphoAuthToken> = renphoResult {
        val token = checkNotNull(authStore.renphoToken.first()) { "Renpho login is required" }
        check(token.token.isNotBlank() && token.userId > 0) { "Stored Renpho token is invalid; log in again" }
        check(!token.isExpired()) { "Renpho session expired; log in again" }
        token
    }

    suspend fun clearRenphoToken() = authStore.clearRenphoToken()

    // CLEAN UP
    suspend fun clear() = authStore.clear()
}