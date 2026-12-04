package paufregi.connectfeed.presentation.app.profiles.edit

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.Course
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.core.models.Profile

class ProfileStateTest {

    private val runningCourse = Course(1, "Running", 5.0, ActivityType.Running)
    private val trailCourse = Course(2, "Trail", 8.0, ActivityType.TrailRunning)
    private val cyclingCourse = Course(3, "Cycling", 20.0, ActivityType.Cycling)
    private val anyCourse = Course(4, "Any", 1.0, ActivityType.Any)

    @Test
    fun `is new - zero id`() {
        assertThat(ProfileState(profile = Profile(id = 0)).isNew).isTrue()
    }

    @Test
    fun `is new - existing id`() {
        assertThat(ProfileState(profile = Profile(id = 1)).isNew).isFalse()
    }

    @Test
    fun `available courses`() {
        val state = ProfileState(
            profile = Profile(type = ActivityType.TrackRunning),
            courses = listOf(cyclingCourse, trailCourse, anyCourse, runningCourse),
        )

        assertThat(state.availableCourses).containsExactly(trailCourse, anyCourse, runningCourse).inOrder()
    }

    @Test
    fun `available courses - no compatible`() {
        val state = ProfileState(
            profile = Profile(type = ActivityType.Swimming),
            courses = listOf(runningCourse, cyclingCourse),
        )

        assertThat(state.availableCourses).isEmpty()
    }

    @Test
    fun `can save - any type without event type`() {
        val state = ProfileState(profile = Profile(name = "Profile", type = ActivityType.Any))

        assertThat(state.canSave).isTrue()
    }

    @Test
    fun `can save - specific type with event type`() {
        val state = ProfileState(
            profile = Profile(name = "Running", type = ActivityType.Running, eventType = EventType.Training),
        )

        assertThat(state.canSave).isTrue()
    }

    @Test
    fun `cannot save - specific type without event type`() {
        val state = ProfileState(profile = Profile(name = "Running", type = ActivityType.Running))

        assertThat(state.canSave).isFalse()
    }

    @Test
    fun `cannot save - blank name`() {
        val emptyName = ProfileState(profile = Profile(name = "", type = ActivityType.Any))
        val whitespaceName = ProfileState(
            profile = Profile(name = "  ", type = ActivityType.Running, eventType = EventType.Training),
        )

        assertThat(emptyName.canSave).isFalse()
        assertThat(whitespaceName.canSave).isFalse()
    }
}
