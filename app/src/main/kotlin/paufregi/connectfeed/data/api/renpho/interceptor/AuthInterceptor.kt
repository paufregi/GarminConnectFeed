package paufregi.connectfeed.data.api.renpho.interceptor

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Interceptor
import okhttp3.Response
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.utils.failedAuthResponse
import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.fold

@Singleton
class AuthInterceptor @Inject constructor(
    private val repo: AuthRepository,
) : Interceptor {
    private val refreshMutex = Mutex()

    override fun intercept(chain: Interceptor.Chain): Response =
        runBlocking(Dispatchers.IO) {
            getOrRefreshToken().fold (
                onSuccess = { token ->
                    chain.proceed(
                        chain.request().newBuilder()
                            .header("token", token.token)
                            .header("userId", token.userId.toString())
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

            val token = current ?: throw IllegalStateException("No Renpho token found")

            repo.getRenphoTimeToken(token.userId, token.token)
                .onSuccess { repo.saveRenphoToken(it) }
        }
}
