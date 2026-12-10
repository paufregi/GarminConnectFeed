package paufregi.connectfeed.data.api.renpho.interceptors

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Interceptor
import okhttp3.Response
import paufregi.connectfeed.core.utils.toResult
import paufregi.connectfeed.data.api.renpho.RenphoAuth
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.utils.failedAuthResponse
import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val repo: AuthRepository,
    private val renphoAuth: RenphoAuth,
    @param:Named("RenphoAppVersion") private val appVersion: String,
    @param:Named("RenphoPlatform") private val platform: String,
) : Interceptor {
    private val refreshMutex = Mutex()

    override fun intercept(chain: Interceptor.Chain): Response =
        runBlocking(Dispatchers.IO) {
            getOrRefreshToken().fold(
                onSuccess = { token ->
                    chain.proceed(
                        chain.request().newBuilder()
                            .header("token", token.token)
                            .header("userId", token.userId.toString())
                            .header("appVersion", appVersion)
                            .header("platform", platform)
                            .build()
                    )
                },
                onFailure = { failedAuthResponse(chain.request(), it.message ?: "Unknown error") },
            )
        }

    private suspend fun getOrRefreshToken(): Result<AuthTokenDto> =
        refreshMutex.withLock {
            val current = repo.getRenphoToken().firstOrNull()
            if (current != null && !current.isExpired()) {
                return@withLock Result.success(current)
            }

            runCatching {
                val token = current ?: throw IllegalStateException("No Renpho token found")
                val tokenData = renphoAuth.getTokenTime(
                    token = token.token,
                    userId = token.userId,
                    appVersion = appVersion,
                ).toResult().getOrThrow()

                val userId = tokenData.userId ?: throw IllegalStateException("Renpho token response is missing userId")
                val expiresAt = tokenData.expiresAt ?: throw IllegalStateException("Renpho token response is missing expiration")
                require(userId == token.userId) { "Renpho token response userId does not match token userId" }

                val replacement = tokenData.token?.takeIf { it.isNotBlank() } ?: token.token
                AuthTokenDto(token = replacement, userId = userId, expiresAt = expiresAt.toEpochMilliseconds())
            }.onSuccess { repo.saveRenphoToken(it) }
        }
}
