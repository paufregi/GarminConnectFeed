package paufregi.connectfeed.data.repository

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Before
import org.junit.Test
import paufregi.connectfeed.data.api.renpho.Renpho
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.BodyScaleDto
import paufregi.connectfeed.data.api.renpho.models.DeviceInfoDto
import paufregi.connectfeed.data.api.renpho.models.MeasurementRequestDto
import paufregi.connectfeed.data.api.renpho.models.RenphoResponse
import paufregi.connectfeed.data.api.renpho.models.ScaleTableDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.repository.converters.RenphoException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class RenphoRepositoryTest {
    private val api = mockk<Renpho>()
    private val auth = mockk<AuthRepository>()
    private val repo = RenphoRepository(api, auth)

    @Before
    fun setup() {
        coEvery { auth.getActiveRenphoToken() } returns Result.success(
            AuthTokenDto("session", 123, Long.MAX_VALUE)
        )
    }

    private fun scales(vararg scales: ScaleTableDto) {
        coEvery { api.getDeviceInfo("session", 123) } returns Response.success(
            RenphoResponse(101, "OK", DeviceInfoDto(scales.toList()))
        )
    }

    private fun page(table: String, measurements: List<BodyScaleDto>, page: Int = 1, user: Long = 123) {
        coEvery {
            api.getMeasurements("session", 123, MeasurementRequestDto(listOf("$user"), table, page))
        } returns Response.success(RenphoResponse(101, "OK", measurements))
    }

    private fun measurement(time: Long, weight: Double = 72.3) =
        BodyScaleDto(id = time, timeStamp = time, weight = weight, weightUnit = 1)

    @Test
    fun `Latest weight compares all pages and matching scale tables without assuming order`() = runTest {
        scales(
            ScaleTableDto(listOf(123), 51, "first"),
            ScaleTableDto(listOf(123), 1, "second"),
            ScaleTableDto(listOf(456), 1, "other-user"),
        )
        val firstPage = (1L..50L).map { measurement(it) }
        val latest = measurement(1000)
        page("first", firstPage)
        page("first", listOf(latest), page = 2)
        page("second", listOf(measurement(500)))

        assertThat(repo.getLatestWeight().getOrThrow()).isEqualTo(latest)

        coVerify(exactly = 3) { api.getMeasurements(any(), any(), any()) }
        coVerify(exactly = 0) { api.getMeasurements(any(), any(), match { it.tableName == "other-user" }) }
    }

    @Test
    fun `Family member and explicit table use account headers but selected measurement user`() = runTest {
        scales(
            ScaleTableDto(listOf(123), 1, "account"),
            ScaleTableDto(listOf(456), 1, "family"),
            ScaleTableDto(listOf(456), 1, "other"),
        )
        val latest = measurement(100)
        page("family", listOf(latest), user = 456)

        assertThat(repo.getLatestWeight(userId = 456, tableName = "family").getOrThrow()).isEqualTo(latest)

        coVerify(exactly = 1) { api.getMeasurements("session", 123, MeasurementRequestDto(listOf("456"), "family")) }
        coVerify(exactly = 1) { api.getMeasurements(any(), any(), any()) }
    }

    @Test
    fun `No scales or no measurements returns successful absence`() = runTest {
        scales()
        assertThat(repo.getLatestWeight().getOrThrow()).isNull()
        coVerify(exactly = 0) { api.getMeasurements(any(), any(), any()) }

        scales(ScaleTableDto(listOf(123), 0, "empty"))
        page("empty", emptyList())
        assertThat(repo.getLatestWeight().getOrThrow()).isNull()
    }

    @Test
    fun `Exact page boundary requests the final empty page`() = runTest {
        scales(ScaleTableDto(listOf(123), 50, "scale"))
        page("scale", (1L..50L).map { measurement(it) })
        page("scale", emptyList(), page = 2)

        assertThat(repo.getLatestWeight().getOrThrow()?.timeStamp).isEqualTo(50)

        coVerify(exactly = 2) { api.getMeasurements(any(), any(), any()) }
    }

    @Test
    fun `Duplicate scale tables are queried once`() = runTest {
        val scale = ScaleTableDto(listOf(123), 1, "scale")
        scales(scale, scale)
        page("scale", listOf(measurement(100)))

        assertThat(repo.getLatestWeight().getOrThrow()?.timeStamp).isEqualTo(100)

        coVerify(exactly = 1) { api.getMeasurements(any(), any(), any()) }
    }

    @Test
    fun `Discover users and scales for account or family member`() = runTest {
        val users = listOf(UserDto(123, accountName = "Account"), UserDto(456, accountName = "Family"))
        coEvery { api.getFamilyMembers("session", 123) } returns Response.success(RenphoResponse(101, "OK", users))
        val accountScale = ScaleTableDto(listOf(123), 1, "account")
        val familyScale = ScaleTableDto(listOf(456), 1, "family")
        scales(accountScale, familyScale)

        assertThat(repo.getUsers().getOrThrow()).isEqualTo(users)
        assertThat(repo.getScales().getOrThrow()).containsExactly(accountScale)
        assertThat(repo.getScales(456).getOrThrow()).containsExactly(familyScale)
    }

    @Test
    fun `Missing session blocks all data calls`() = runTest {
        coEvery { auth.getActiveRenphoToken() } returns Result.failure(IllegalStateException("Login required"))

        assertThat(repo.getUsers().exceptionOrNull()?.message).isEqualTo("Login required")
        assertThat(repo.getScales().isFailure).isTrue()
        assertThat(repo.getLatestWeight().isFailure).isTrue()

        coVerify(exactly = 0) { api.getDeviceInfo(any(), any()) }
        coVerify(exactly = 0) { api.getFamilyMembers(any(), any()) }
        coVerify(exactly = 0) { api.getMeasurements(any(), any(), any()) }
    }

    @Test
    fun `Unknown table and invalid user fail explicitly`() = runTest {
        scales(ScaleTableDto(listOf(123), 0, "scale"))

        assertThat(repo.getLatestWeight(tableName = "unknown").exceptionOrNull()?.message)
            .isEqualTo("Renpho scale table not found for the selected user")
        assertThat(repo.getLatestWeight(tableName = "").isFailure).isTrue()
        assertThat(repo.getScales(0).isFailure).isTrue()
        assertThat(repo.getLatestWeight(userId = -1).isFailure).isTrue()
        coVerify(exactly = 0) { api.getMeasurements(any(), any(), any()) }
    }

    @Test
    fun `HTTP application missing data and transport failures are explicit Results`() = runTest {
        coEvery { api.getDeviceInfo("session", 123) } returns Response.error(401, "Unauthorized".toResponseBody())
        assertThat(repo.getLatestWeight().exceptionOrNull()).isInstanceOf(HttpException::class.java)

        coEvery { api.getDeviceInfo("session", 123) } returns Response.success(RenphoResponse(403, "Forbidden"))
        assertThat(repo.getLatestWeight().exceptionOrNull()).isInstanceOf(RenphoException::class.java)

        coEvery { api.getDeviceInfo("session", 123) } returns Response.success(RenphoResponse(101, "OK"))
        assertThat(repo.getLatestWeight().exceptionOrNull()?.message).isEqualTo("Missing Renpho response data")

        coEvery { api.getDeviceInfo("session", 123) } throws IOException("offline")
        assertThat(repo.getScales().exceptionOrNull()?.message).isEqualTo("offline")
    }

    @Test
    fun `Failure on a later page does not return a stale partial result`() = runTest {
        scales(ScaleTableDto(listOf(123), 51, "scale"))
        page("scale", (1L..50L).map { measurement(it) })
        coEvery {
            api.getMeasurements("session", 123, MeasurementRequestDto(listOf("123"), "scale", 2))
        } returns Response.success(RenphoResponse(401, "Expired"))

        assertThat(repo.getLatestWeight().exceptionOrNull()).isInstanceOf(RenphoException::class.java)
    }

    @Test
    fun `Missing or invalid weight and timestamp are not silently ignored`() = runTest {
        scales(ScaleTableDto(listOf(123), 1, "scale"))
        for (data in listOf(
            BodyScaleDto(timeStamp = 100),
            BodyScaleDto(weight = 72.3),
            measurement(0),
            measurement(100, 0.0),
            measurement(100, Double.NaN),
        )) {
            page("scale", listOf(data))
            assertThat(repo.getLatestWeight().isFailure).isTrue()
        }
    }

    @Test
    fun `Cancellation escapes the repository`() = runTest {
        coEvery { api.getDeviceInfo("session", 123) } throws CancellationException("cancelled")
        try {
            repo.getLatestWeight()
            throw AssertionError("Expected cancellation")
        } catch (error: CancellationException) {
            assertThat(error.message).isEqualTo("cancelled")
        }
    }
}
