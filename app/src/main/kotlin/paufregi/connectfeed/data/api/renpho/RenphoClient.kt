package paufregi.connectfeed.data.api.renpho

import kotlinx.serialization.json.JsonElement
import paufregi.connectfeed.core.utils.toResult
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.BodyCompositionScaleCountResponseDto
import paufregi.connectfeed.data.api.renpho.models.BodyScaleMeasurementDto
import paufregi.connectfeed.data.api.renpho.models.GetDeviceInfoResponseDto
import paufregi.connectfeed.data.api.renpho.models.QueryMeasurementDataRequestDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RenphoClient @Inject constructor(
    private val renphoAuth: RenphoAuth,
    private val renpho: Renpho,
    private val authRepository: AuthRepository,
    private val appVersion: String,
    private val platform: String,
) {
    suspend fun login(username: String, password: String): Result<RenphoSession> = runCatching {
        val request = RenphoDefaults.loginRequest(username, password, appVersion, platform)

        val authData = renphoAuth.login(
            request = request,
            appVersion = appVersion,
            platform = platform,
        ).toResult().getOrThrow()

        val user = authData.login ?: throw IllegalStateException("Renpho login response is missing user data")
        val token = user.token?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Renpho login response is missing token")

        val tokenData = renphoAuth.getTokenTime(
            token = token,
            userId = user.id,
            appVersion = appVersion,
        ).toResult().getOrThrow()

        val expiresAt = tokenData.expiresAt ?: throw IllegalStateException("Renpho token response is missing expiration")
        val userId = tokenData.userId ?: throw IllegalStateException("Renpho token response is missing userId")
        require(userId == user.id) { "Renpho token response userId does not match login userId" }
        authRepository.saveRenphoToken(
            AuthTokenDto(token = token, userId = userId, expiresAt = expiresAt.toEpochMilliseconds())
        )

        RenphoSession(
            token = token,
            userId = userId,
            expiresAt = expiresAt.toEpochMilliseconds(),
        )
    }

    suspend fun getDeviceInfo(): Result<GetDeviceInfoResponseDto> = runCatching {
        renpho.getDeviceInfo().toResult().getOrThrow()
    }

    suspend fun getFamilyMembers(): Result<List<UserDto>> = runCatching {
        renpho.queryFamilyMembers().toResult(emptyList()).getOrThrow()
    }

    suspend fun getBodyCompositionScaleCount(): Result<BodyCompositionScaleCountResponseDto> = runCatching {
        renpho.getBodyCompositionScaleCount().toResult().getOrThrow()
    }

    suspend fun uploadMeasureData(request: JsonElement): Result<JsonElement> = runCatching {
        renpho.uploadMeasureData(request).toResult().getOrThrow()
    }

    suspend fun getBodyScaleMeasurements(
        session: RenphoSession,
        tableName: String,
        totalCount: Int,
        userId: Long = session.userId,
    ): Result<List<BodyScaleMeasurementDto>> = runCatching {
        val result = mutableListOf<BodyScaleMeasurementDto>()
        var page = 1

        while (result.size < totalCount) {
            val payload = QueryMeasurementDataRequestDto(
                pageNum = page,
                pageSize = PAGE_SIZE,
                userIds = listOf(userId.toString()),
                tableName = tableName,
            )
            val chunk = renpho.queryMeasurementData(
                request = payload,
            ).toResult(emptyList()).getOrThrow()

            if (chunk.isEmpty()) {
                break
            }

            result += chunk
            page++
        }

        result.newestFirst()
    }

    suspend fun getBodyCompositionMeasurements(
        session: RenphoSession,
        tableName: String,
        totalCount: Int? = null,
        userId: Long = session.userId,
    ): Result<List<BodyScaleMeasurementDto>> = runCatching {
        val result = mutableListOf<BodyScaleMeasurementDto>()
        var page = 1

        while (totalCount == null || result.size < totalCount) {
            val payload = QueryMeasurementDataRequestDto(
                pageNum = page,
                pageSize = PAGE_SIZE,
                userIds = listOf(userId.toString()),
                tableName = tableName,
            )
            val chunk = renpho.queryBodyCompositionMeasurementData(
                request = payload,
            ).toResult(emptyList()).getOrThrow()

            if (chunk.isEmpty()) {
                break
            }

            result += chunk
            if (totalCount == null && chunk.size < PAGE_SIZE) {
                break
            }
            page++
        }

        result.newestFirst()
    }

    suspend fun getBodyScaleMeasurements(username: String, password: String): Result<List<BodyScaleMeasurementDto>> =
        login(username, password).fold(
            onSuccess = { session ->
                getDeviceInfo().fold(
                    onSuccess = { info ->
                        val scale = info.scale.firstOrNull { it.count > 0 && session.userId in it.userIds }
                            ?: return@fold Result.success(emptyList())
                        getBodyScaleMeasurements(
                            session = session,
                            tableName = scale.tableName,
                            totalCount = scale.count,
                            userId = session.userId,
                        )
                    },
                    onFailure = { Result.failure(it) },
                )
            },
            onFailure = { Result.failure(it) },
        )

    suspend fun getFamilyMembers(username: String, password: String): Result<List<UserDto>> =
        login(username, password).fold(
            onSuccess = { getFamilyMembers() },
            onFailure = { Result.failure(it) },
        )

    suspend fun getBodyCompositionMeasurements(
        username: String,
        password: String,
    ): Result<List<BodyScaleMeasurementDto>> =
        login(username, password).fold(
            onSuccess = { session ->
                getBodyCompositionScaleCount().fold(
                    onSuccess = { countData ->
                        val scale = countData.scale.firstOrNull {
                            it.tableName != null && session.userId in it.userIds
                        } ?: countData.scale.firstOrNull { it.tableName != null }
                            ?: return@fold Result.success(emptyList())
                        getBodyCompositionMeasurements(
                            session = session,
                            tableName = requireNotNull(scale.tableName),
                            totalCount = scale.count.takeIf { it > 0 },
                            userId = session.userId,
                        )
                    },
                    onFailure = { Result.failure(it) },
                )
            },
            onFailure = { Result.failure(it) },
        )

    companion object {
        private const val PAGE_SIZE = 50
    }
}

private fun List<BodyScaleMeasurementDto>.newestFirst(): List<BodyScaleMeasurementDto> =
    sortedByDescending { it.timestamp ?: Long.MIN_VALUE }

data class RenphoSession(
    val token: String,
    val userId: Long,
    val expiresAt: Long,
)
