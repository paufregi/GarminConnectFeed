package paufregi.connectfeed.data.repository

import paufregi.connectfeed.data.api.renpho.Renpho
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.BodyScaleDto
import paufregi.connectfeed.data.api.renpho.models.MeasurementRequestDto
import paufregi.connectfeed.data.api.renpho.models.ScaleTableDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.repository.converters.renphoData
import paufregi.connectfeed.data.repository.converters.renphoResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RenphoRepository @Inject constructor(
    private val renpho: Renpho,
    private val authRepository: AuthRepository,
) {
    suspend fun getUsers(): Result<List<UserDto>> = renphoResult {
        val auth = authRepository.getActiveRenphoToken().getOrThrow()
        renpho.getFamilyMembers(auth.token, auth.userId).renphoData()
    }

    suspend fun getScales(userId: Long? = null): Result<List<ScaleTableDto>> = renphoResult {
        val auth = authRepository.getActiveRenphoToken().getOrThrow()
        scales(auth, userId ?: auth.userId)
    }

    suspend fun getLatestWeight(
        userId: Long? = null,
        tableName: String? = null,
    ): Result<BodyScaleDto?> = renphoResult {
        val auth = authRepository.getActiveRenphoToken().getOrThrow()
        val selectedUserId = userId ?: auth.userId
        val scales = scales(auth, selectedUserId).let { tables ->
            if (tableName == null) tables
            else {
                require(tableName.isNotBlank()) { "Renpho table name must not be blank" }
                tables.filter { it.tableName == tableName }.also {
                    require(it.isNotEmpty()) { "Renpho scale table not found for the selected user" }
                }
            }
        }
        var latest: BodyScaleDto? = null
        var latestTimestamp = Long.MIN_VALUE
        for (scale in scales.distinctBy { it.tableName }) {
            var page = 1
            do {
                val measurements = renpho.getMeasurements(
                    auth.token,
                    auth.userId,
                    MeasurementRequestDto(
                        userIds = listOf(selectedUserId.toString()),
                        tableName = scale.tableName,
                        pageNum = page,
                        pageSize = PAGE_SIZE,
                    )
                ).renphoData()
                for (measurement in measurements) {
                    val weight = requireNotNull(measurement.weight) { "Renpho measurement has no weight" }
                    require(weight.isFinite() && weight > 0) { "Renpho measurement has an invalid weight" }
                    val timestamp = requireNotNull(measurement.timeStamp) {
                        "Renpho measurement has no timestamp"
                    }
                    require(timestamp > 0) { "Renpho measurement has an invalid timestamp" }
                    if (timestamp > latestTimestamp) {
                        latest = measurement
                        latestTimestamp = timestamp
                    }
                }
                page++
                // The API has no documented sort order, so inspect every page.
            } while (measurements.size == PAGE_SIZE)
        }
        latest
    }

    private suspend fun scales(auth: AuthTokenDto, userId: Long): List<ScaleTableDto> {
        require(userId > 0) { "Renpho user ID must be positive" }
        return renpho.getDeviceInfo(auth.token, auth.userId).renphoData().scale
            .filter { userId in it.userIds }
    }

    private companion object {
        const val PAGE_SIZE = 50
    }
}
