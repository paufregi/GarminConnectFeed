package paufregi.connectfeed.presentation.app.activities.quickedit

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import paufregi.connectfeed.core.models.Activity
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.Gear
import paufregi.connectfeed.core.models.GearType
import paufregi.connectfeed.core.models.Profile

class QuickQuickEditStateTest {

    private val shoe = Gear("1", "Shoe", GearType.Shoe)
    private val bike = Gear("2", "Bike", GearType.Bike)
    private val unknownGear = Gear("3", "Other", GearType.Unknown)

    @Test
    fun `available profiles`() {
        val running = Profile(id = 1, name = "Running", type = ActivityType.Running)
        val trail = Profile(id = 2, name = "Trail", type = ActivityType.TrailRunning)
        val cycling = Profile(id = 3, name = "Cycling", type = ActivityType.Cycling)
        val any = Profile(id = 4, name = "Any", type = ActivityType.Any)
        val state = QuickEditState(
            activity = Activity.EMPTY.copy(type = ActivityType.TrackRunning),
            profiles = listOf(cycling, trail, any, running),
        )

        assertThat(state.availableProfiles).containsExactly(trail, any, running).inOrder()
    }

    @Test
    fun `available profiles - no compatible`() {
        val state = QuickEditState(
            activity = Activity.EMPTY.copy(type = ActivityType.Swimming),
            profiles = listOf(
                Profile(id = 1, type = ActivityType.Running),
                Profile(id = 2, type = ActivityType.Cycling),
            ),
        )

        assertThat(state.availableProfiles).isEmpty()
    }

    @Test
    fun `available gears - bike`() {
        val state = QuickEditState(
            activity = Activity.EMPTY.copy(type = ActivityType.RoadBiking),
            gears = listOf(shoe, unknownGear, bike),
        )

        assertThat(state.availableGears).containsExactly(unknownGear, bike).inOrder()
    }

    @Test
    fun `available gears - shoes`() {
        val state = QuickEditState(
            activity = Activity.EMPTY.copy(type = ActivityType.Hiking),
            gears = listOf(bike, shoe),
        )

        assertThat(state.availableGears).containsExactly(shoe)
    }

    @Test
    fun `available gears - no compatible`() {
        val state = QuickEditState(
            activity = Activity.EMPTY.copy(type = ActivityType.Swimming),
            gears = listOf(shoe, bike),
        )

        assertThat(state.availableGears).isEmpty()
    }

    @Test
    fun `can save`() {
        val state = QuickEditState(profile = Profile(id = 1, name = "Running"))

        assertThat(state.canSave).isTrue()
    }

    @Test
    fun `cannot save`() {
        val state = QuickEditState()

        assertThat(state.canSave).isFalse()
    }
}
