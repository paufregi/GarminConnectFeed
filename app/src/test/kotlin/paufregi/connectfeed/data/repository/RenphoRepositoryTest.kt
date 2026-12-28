package paufregi.connectfeed.data.repository

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Test
import paufregi.connectfeed.data.api.renpho.Renpho
import paufregi.connectfeed.data.api.renpho.models.DeviceInfoDto
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import retrofit2.Response

class RenphoRepositoryTest {
    private val renpho = mockk<Renpho>()
    private val repo = RenphoRepository(renpho)

    @After
    fun tearDown() {
        confirmVerified(renpho)
        clearAllMocks()
    }

    @Test
    fun `Get device info`() = runTest {
        val deviceInfo = DeviceInfoDto(
            scale = listOf(DeviceInfoDto.ScaleDto(userIds = listOf(1), count = 2, tableName = "measurements"))
        )
        coEvery { renpho.getDeviceInfo() } returns Response.success(deviceInfo)

        val result = repo.getDeviceInfo()

        assertThat(result.getOrThrow()).isEqualTo(deviceInfo)
        coVerify(exactly = 1) { renpho.getDeviceInfo() }
    }

    @Test
    fun `Get device info - failure`() = runTest {
        coEvery { renpho.getDeviceInfo() } returns Response.error(400, "device error".toResponseBody())

        val result = repo.getDeviceInfo()

        assertThat(result.exceptionOrNull()).hasMessageThat().isEqualTo("device error")
        coVerify(exactly = 1) { renpho.getDeviceInfo() }
    }

    @Test
    fun `Query family members`() = runTest {
        val members = listOf(UserDto(id = 1, name = "Member"))
        coEvery { renpho.queryFamilyMembers(EmptyRequestDto) } returns Response.success(members)

        val result = repo.queryFamilyMembers()

        assertThat(result.getOrThrow()).isEqualTo(members)
        coVerify(exactly = 1) { renpho.queryFamilyMembers(EmptyRequestDto) }
    }

    @Test
    fun `Query family members - empty list`() = runTest {
        coEvery { renpho.queryFamilyMembers(EmptyRequestDto) } returns Response.success(emptyList())

        val result = repo.queryFamilyMembers()

        assertThat(result.getOrThrow()).isEmpty()
        coVerify(exactly = 1) { renpho.queryFamilyMembers(EmptyRequestDto) }
    }

    @Test
    fun `Query family members - failure`() = runTest {
        coEvery { renpho.queryFamilyMembers(EmptyRequestDto) } returns Response.error(400, "family error".toResponseBody())

        val result = repo.queryFamilyMembers()

        assertThat(result.exceptionOrNull()).hasMessageThat().isEqualTo("family error")
        coVerify(exactly = 1) { renpho.queryFamilyMembers(EmptyRequestDto) }
    }
}
