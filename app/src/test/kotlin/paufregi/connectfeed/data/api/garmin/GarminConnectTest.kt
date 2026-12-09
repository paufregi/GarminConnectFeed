package paufregi.connectfeed.data.api.garmin

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.activitiesJson
import paufregi.connectfeed.activityJson
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.core.models.GearType
import paufregi.connectfeed.coursesJson
import paufregi.connectfeed.data.api.garmin.interceptors.AuthInterceptor
import paufregi.connectfeed.data.api.garmin.models.ActivityDto
import paufregi.connectfeed.data.api.garmin.models.ActivityTypeDto
import paufregi.connectfeed.data.api.garmin.models.CourseDto
import paufregi.connectfeed.data.api.garmin.models.GearDto
import paufregi.connectfeed.data.api.garmin.models.SummaryActivityDto
import paufregi.connectfeed.data.api.garmin.models.UpdateActivityDto
import paufregi.connectfeed.data.api.garmin.models.UserProfileDto
import paufregi.connectfeed.data.api.garmin.models.WorkoutDto
import paufregi.connectfeed.gearsJson
import paufregi.connectfeed.userProfileJson
import paufregi.connectfeed.workoutJson
import java.io.File
import java.time.LocalDateTime

class GarminConnectTest {

    @JvmField @Rule val server = MockServer()

    private lateinit var api: GarminConnect
    private val authInterceptor = mockk<AuthInterceptor>()

    val chain = slot<Interceptor.Chain>()

    private val testFile = File.createTempFile("test", "test")
    private val fitFile =
        MultipartBody.Part.createFormData("fit", testFile.name, testFile.asRequestBody())

    @Before
    fun setup() {
        api = GarminConnect.client(authInterceptor, server.url("/").toString())
        every {
            authInterceptor.intercept(capture(chain))
        } answers {
            chain.captured.proceed(chain.captured.request())
        }
    }

    @After
    fun tearDown() {
        confirmVerified(authInterceptor)
        clearAllMocks()
    }

    @Test
    fun `Get user profile`() = runTest {
        server.enqueue(code = 200, body = userProfileJson)

        val res = api.getUserProfile()

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(UserProfileDto(1, "Paul", "https://profile.image.com/large.jpg"))
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get user profile - failure`() = runTest {
        server.enqueue(400)

        val res = api.getUserProfile()

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Upload file`() = runTest {
        server.enqueue(200)

        val res = api.uploadFile(fitFile)

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/upload-service/upload")
        assertThat(res.isSuccessful).isTrue()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Upload file - failure`() = runTest {
        server.enqueue(400)

        val res = api.uploadFile(fitFile)

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get activities`() = runTest {
        server.enqueue(code = 200, body = activitiesJson)

        val res = api.getActivities(limit = 3)

        val expected = listOf(
            SummaryActivityDto(
                id = 1,
                name = "Activity 1",
                distance = 17803.69921875,
                trainingEffectLabel = "RECOVERY",
                type = ActivityTypeDto(id = 10, key = "road_biking", type = ActivityType.RoadBiking),
                eventType = EventType.Transportation,
                startTime = LocalDateTime.of(2024, 10, 24, 20, 15),
                workoutId = 1
            ),
            SummaryActivityDto(
                id = 2,
                name = "Activity 2",
                distance = 17759.779296875,
                trainingEffectLabel = "RECOVERY",
                type = ActivityTypeDto(id = 10, key = "road_biking", type = ActivityType.RoadBiking),
                eventType = EventType.Transportation,
                startTime = LocalDateTime.of(2024, 10, 24, 6, 52, 48),
                workoutId = 2
            )
        )

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(expected)
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get activities - failure`() = runTest {
        server.enqueue(400)

        val res = api.getActivities(limit = 3)

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get activity`() = runTest {
        server.enqueue(code = 200, body = activityJson)

        val res = api.getActivity(1)

        val expected = ActivityDto(
            id = 1,
            name = "Activity 1",
            type = ActivityTypeDto(id = 10, key = "road_biking", type = ActivityType.RoadBiking),
            eventType = EventType.Transportation,
            summary = ActivityDto.SummaryDto(
                startTime = LocalDateTime.of(2024, 10, 24, 20, 15),
                distance = 17803.69921875,
                trainingEffectLabel = "RECOVERY",
                feel = 50f,
                effort = 20f
            ),
            metadata = ActivityDto.MetadataDto(workoutId = 1)
        )

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(expected)
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get activity - failure`() = runTest {
        server.enqueue(400)

        val res = api.getActivity(1)

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Update activity`() = runTest {
        server.enqueue(200)
        val updateActivity = UpdateActivityDto(
            id = 1,
            name = "newName",
            description = "newDescription",
            eventType = EventType.Training,
            metadata = UpdateActivityDto.MetadataDto(courseId = 1),
            summary = UpdateActivityDto.SummaryDto(500, null, null),
        )
        val res = api.updateActivity(id = 1, updateActivity = updateActivity)

        assertThat(res.isSuccessful).isTrue()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Update activity - failure`() = runTest {
        server.enqueue(400)
        val updateActivity = UpdateActivityDto(
            id = 1,
            name = "newName",
            description = "newDescription",
            eventType = EventType.Training,
            metadata = UpdateActivityDto.MetadataDto(courseId = 1),
            summary = UpdateActivityDto.SummaryDto(500, null, null),
        )
        val res = api.updateActivity(id = 1, updateActivity = updateActivity)

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get course`() = runTest {
        server.enqueue(code = 200, body = coursesJson)

        val res = api.getCourses()

        val expected = listOf(
            CourseDto(id = 1, name = "Course 1", distance = 10234.81, type = ActivityTypeDto(id = 1, key = "running", type = ActivityType.Running)),
            CourseDto(id = 2, name = "Course 2", distance = 15007.59, type = ActivityTypeDto(id = 10, key = "road_biking", type = ActivityType.RoadBiking))
        )

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(expected)
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get course - empty`() = runTest {
        server.enqueue(code = 200, body = "[]")

        val res = api.getCourses()

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEmpty()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get course - failure`() = runTest {
        server.enqueue(400)

        val res = api.getCourses()

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get workout`() = runTest {
        server.enqueue(code = 200, body = workoutJson)

        val res = api.getWorkout(1)

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(WorkoutDto(id = 1, name = "Power - Zone 6"))
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get workout - failure`() = runTest {
        server.enqueue(400)

        val res = api.getWorkout(1)

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get gears`() = runTest {
        server.enqueue(code = 200, body = gearsJson)

        val res = api.getGears()

        val expected = listOf(
            GearDto(
                id = "522f1e21-0822-451d-88a3-b0b661802c2f",
                brand = "Mizuno",
                model = "Neo Vista",
                name = null,
                type = GearType.Shoe,
                distance = 51955.4501953125
            ),
            GearDto(
                id = "789dccf8-b669-4903-bf46-7d8d9369124e",
                brand = "Giant",
                model = "Contend AR",
                name = "Nova",
                type = GearType.Bike,
                distance = 17226955.28363037
            ),
        )

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(expected)
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get gears - empty`() = runTest {
        server.enqueue(code = 200, body = "[]")

        val res = api.getGears()

        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(emptyList<GearDto>())
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get gears - failure`() = runTest {
        server.enqueue(400)

        val res = api.getGears()

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Associate gears`() = runTest {
        server.enqueue(200)

        val gears = listOf("522f1e21-0822-451d-88a3-b0b661802c2f", "789dccf8-b669-4903-bf46-7d8d9369124e")
        val res = api.associateGears(activityId = 1, gears = gears)

        assertThat(res.isSuccessful).isTrue()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Associate gears - failure`() = runTest {
        server.enqueue(400)

        val gears = listOf("522f1e21-0822-451d-88a3-b0b661802c2f")
        val res = api.associateGears(activityId = 1, gears = gears)

        assertThat(res.isSuccessful).isFalse()
        verify { authInterceptor.intercept(any()) }
    }
}