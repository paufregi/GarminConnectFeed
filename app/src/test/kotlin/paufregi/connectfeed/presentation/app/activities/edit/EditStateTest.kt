package paufregi.connectfeed.presentation.app.activities.edit

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import paufregi.connectfeed.core.models.Activity
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.Course
import paufregi.connectfeed.core.models.Gear
import paufregi.connectfeed.core.models.GearType

class EditStateTest {

    private val runningCourse = Course(1, "Running", 5.0, ActivityType.Running)
    private val trailCourse = Course(2, "Trail", 8.0, ActivityType.TrailRunning)
    private val cyclingCourse = Course(3, "Cycling", 20.0, ActivityType.Cycling)
    private val anyCourse = Course(4, "Any", 1.0, ActivityType.Any)
    private val shoe = Gear("1", "Shoe", GearType.Shoe)
    private val bike = Gear("2", "Bike", GearType.Bike)
    private val unknownGear = Gear("3", "Other", GearType.Unknown)

    @Test
    fun `available courses`() {
        val state = EditState(
            activity = Activity.EMPTY.copy(type = ActivityType.TrackRunning),
            courses = listOf(cyclingCourse, trailCourse, anyCourse, runningCourse),
        )

        assertThat(state.availableCourses).containsExactly(trailCourse, anyCourse, runningCourse).inOrder()
    }

    @Test
    fun `available courses - no compatible`() {
        val state = EditState(
            activity = Activity.EMPTY.copy(type = ActivityType.Swimming),
            courses = listOf(runningCourse, cyclingCourse),
        )

        assertThat(state.availableCourses).isEmpty()
    }

    @Test
    fun `available gears - bike`() {
        val state = EditState(
            activity = Activity.EMPTY.copy(type = ActivityType.RoadBiking),
            gears = listOf(shoe, unknownGear, bike),
        )

        assertThat(state.availableGears).containsExactly(unknownGear, bike).inOrder()
    }

    @Test
    fun `available gears - shoes`() {
        val state = EditState(
            activity = Activity.EMPTY.copy(type = ActivityType.Hiking),
            gears = listOf(bike, shoe),
        )

        assertThat(state.availableGears).containsExactly(shoe)
    }

    @Test
    fun `available gears - no compatible`() {
        val state = EditState(
            activity = Activity.EMPTY.copy(type = ActivityType.Swimming),
            gears = listOf(shoe, bike),
        )

        assertThat(state.availableGears).isEmpty()
    }
}
