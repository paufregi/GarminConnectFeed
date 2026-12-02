package paufregi.connectfeed.data.repository

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Test
import paufregi.connectfeed.athlete
import paufregi.connectfeed.core.models.Activity
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.Gear
import paufregi.connectfeed.core.models.GearType
import paufregi.connectfeed.data.api.strava.Strava
import paufregi.connectfeed.data.api.strava.models.ActivityDto
import paufregi.connectfeed.data.api.strava.models.SportType
import paufregi.connectfeed.data.api.strava.models.UpdateActivityDto
import paufregi.connectfeed.data.api.strava.models.UpdateAthleteDto
import retrofit2.Response
import java.time.LocalDateTime

class StravaRepositoryTest {

    private lateinit var repo: StravaRepository
    private val strava = mockk<Strava>()

    @Before
    fun setup() {
        repo = StravaRepository(strava)
    }

    @After
    fun tearDown() {
        confirmVerified(strava)
        clearAllMocks()
    }

    @Test
    fun `Get athlete`() = runTest {
        coEvery { strava.getAthlete() } returns Response.success(athlete)

        val res = repo.getAthlete()

        assertThat(res.isSuccess).isTrue()
        coVerify { strava.getAthlete() }
    }

    @Test
    fun `Get athlete - failure`() = runTest {
        coEvery { strava.getAthlete() } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val res = repo.getAthlete()

        assertThat(res.isSuccess).isFalse()
        coVerify { strava.getAthlete() }
    }

    @Test
    fun `Get activities`() = runTest {
        val activities = listOf(
            ActivityDto(
                id = 1,
                name = "activity_1",
                distance = 10234.00,
                sportType = SportType.Run,
                startDate = LocalDateTime.of(2018, 5, 2, 12, 15, 9)
            ),
            ActivityDto(
                id = 2,
                name = "activity_2",
                distance = 17759.00,
                sportType = SportType.Ride,
                startDate = LocalDateTime.of(2018, 4, 30, 12, 35, 51)
            )
        )
        coEvery { strava.getActivities(perPage = any()) } returns Response.success(activities)

        val res = repo.getActivities(limit = 5)

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(activities)
        coVerify { strava.getActivities(perPage = 5) }
    }

    @Test
    fun `Get Strava activities - empty list`() = runTest {
        coEvery { strava.getActivities(perPage = any()) } returns Response.success(emptyList())

        val res = repo.getActivities(limit = 5)

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEmpty()
        coVerify { strava.getActivities(perPage = 5) }
    }

    @Test
    fun `Get Strava activities - failure`() = runTest {
        coEvery { strava.getActivities(perPage = any()) } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val res = repo.getActivities(limit = 5)

        assertThat(res.isSuccess).isFalse()
        coVerify { strava.getActivities(perPage = 5) }
    }

    @Test
    fun `Update athlete`() = runTest {
        coEvery { strava.updateAthlete(any()) } returns Response.success(Unit)

        val expectedRequest = UpdateAthleteDto(weight = 75.9f)

        val res = repo.updateAthlete(weight = 75.9f)

        assertThat(res.isSuccess).isTrue()
        coVerify { strava.updateAthlete(expectedRequest) }
    }

    @Test
    fun `Update athlete - failure`() = runTest {
        coEvery { strava.updateAthlete(any()) } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val expectedRequest = UpdateAthleteDto(weight = 75.9f)

        val res = repo.updateAthlete(weight = 75.9f)

        assertThat(res.isSuccess).isFalse()
        coVerify { strava.updateAthlete(expectedRequest) }
    }

    @Test
    fun `Update strava activity`() = runTest {
        coEvery { strava.updateActivity(any(), any()) } returns Response.success(Unit)

        val activity = Activity(
            id = 1,
            name = "activity",
            distance = 17803.00,
            type = ActivityType.Cycling,
            date = LocalDateTime.of(2022, 5, 2, 12, 15, 9),
            stravaId = 10
        )
        val gear = Gear(
            id = "gear-id",
            stravaId = "strava-gear-id",
            name = "activity",
            type = GearType.Bike,
        )
        val name = "newName"
        val description = "newDescription"
        val commute = true

        val expectedRequest = UpdateActivityDto(
            name = name,
            description = description,
            commute = commute,
            gearId = "strava-gear-id"
        )

        val res = repo.updateActivity(
            activity = activity,
            name = name,
            description = description,
            commute = commute,
            gear = gear
        )

        assertThat(res.isSuccess).isTrue()
        coVerify { strava.updateActivity(activity.stravaId!!, expectedRequest) }
    }

    @Test
    fun `Update strava activity - without gear`() = runTest {
        coEvery { strava.updateActivity(any(), any()) } returns Response.success(Unit)

        val activity = Activity(
            id = 1,
            name = "activity",
            distance = 17803.00,
            type = ActivityType.Cycling,
            date = LocalDateTime.of(2022, 5, 2, 12, 15, 9),
            stravaId = 10
        )
        val name = "newName"
        val description = "newDescription"
        val commute = true

        val expectedRequest = UpdateActivityDto(
            name = name,
            description = description,
            commute = commute,
            gearId = null
        )

        val res = repo.updateActivity(
            activity = activity,
            name = name,
            description = description,
            commute = commute,
            gear = null
        )

        assertThat(res.isSuccess).isTrue()
        coVerify { strava.updateActivity(activity.stravaId!!, expectedRequest) }
    }

    @Test
    fun `Update strava activity - failure`() = runTest {
        coEvery { strava.updateActivity(any(), any()) } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val activity = Activity(
            id = 1,
            name = "activity",
            distance = 17803.00,
            type = ActivityType.Cycling,
            date = LocalDateTime.of(2022, 5, 2, 12, 15, 9),
            stravaId = 10
        )
        val name = "newName"
        val description = "newDescription"
        val commute = true

        val expectedRequest = UpdateActivityDto(
            name = name,
            description = description,
            commute = commute,
            gearId = null
        )

        val res = repo.updateActivity(
            activity = activity,
            name = name,
            description = description,
            commute = commute,
            gear = null
        )

        assertThat(res.isSuccess).isFalse()
        coVerify { strava.updateActivity(activity.stravaId!!, expectedRequest) }
    }

    @Test
    fun `Update strava activity - no strava activity`() = runTest {
        coEvery { strava.updateActivity(any(), any()) } returns Response.success(Unit)

        val activity = Activity(
            id = 1,
            name = "activity",
            distance = 17803.00,
            type = ActivityType.Cycling,
            date = LocalDateTime.of(2022, 5, 2, 12, 15, 9),
        )
        val gear = Gear(
            id = "gear-id",
            stravaId = "strava-gear-id",
            name = "activity",
            type = GearType.Bike,
        )
        val name = "newName"
        val description = "newDescription"
        val commute = true

        val res = repo.updateActivity(
            activity = activity,
            name = name,
            description = description,
            commute = commute,
            gear = gear
        )

        assertThat(res.isSuccess).isFalse()
    }
}