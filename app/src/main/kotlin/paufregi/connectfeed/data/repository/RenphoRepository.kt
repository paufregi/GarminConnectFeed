package paufregi.connectfeed.data.repository

import paufregi.connectfeed.core.utils.toResult
import paufregi.connectfeed.data.api.renpho.Renpho
import paufregi.connectfeed.data.api.renpho.models.DeviceInfoDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RenphoRepository @Inject constructor(
    private val renpho: Renpho,
) {
    suspend fun getDeviceInfo(): Result<DeviceInfoDto> =
        renpho.getDeviceInfo().toResult()

    suspend fun queryFamilyMembers(): Result<List<UserDto>> =
        renpho.queryFamilyMembers().toResult()
}
