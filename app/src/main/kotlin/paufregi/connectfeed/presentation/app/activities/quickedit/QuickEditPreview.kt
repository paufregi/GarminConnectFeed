package paufregi.connectfeed.presentation.app.activities.quickedit

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import paufregi.connectfeed.core.models.Activity
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.core.models.Profile
import paufregi.connectfeed.presentation.ui.models.Status
import java.time.LocalDateTime

class QuickEditPreview : PreviewParameterProvider<QuickEditState> {
    override val values = sequenceOf(
        QuickEditState(
            status = Status.Success("Done"),
            activity = Activity(
                id = 1,
                stravaId = 1,
                name = "Morning run",
                type = ActivityType.Running,
                eventType = EventType.Uncategorized,
                date = LocalDateTime.of(2026, 8, 4, 16, 30),
                distance = 5010.0,
            ),
        ),
        QuickEditState(
            status = Status.Failure("Whoops"),
        ),
        QuickEditState(
            status = null,
            activity = Activity(
                id = 1,
                stravaId = 1,
                name = "Morning run",
                type = ActivityType.Running,
                eventType = EventType.Uncategorized,
                date = LocalDateTime.of(2026, 8, 4, 16, 30),
                distance = 5010.0,
                trainingEffect = "Base",
                feel = 50f,
                effort = 50f,
                workoutId = 1,
            ),
            profiles = listOf(
                Profile(
                    id = 1,
                    name = "Profile 1",
                ),
                Profile(
                    id = 2,
                    name = "Profile 2",
                ),
            ),
        ),
        QuickEditState(
            status = null,
            activity = Activity(
                id = 1,
                name = "Morning ride",
                type = ActivityType.Cycling,
                eventType = EventType.Uncategorized,
                date = LocalDateTime.of(2026, 8, 4, 16, 30),
                distance = 15010.0,
                feel = 50f,
                effort = 50f,
                trainingEffect = "Base",
                workoutId = 1,
            ),
            water = 50,
            profile = Profile(
                id = 1,
                name = "Profile 1",
                water = 100,
                customWater = true,
                gear = true,
                feelAndEffort = true,
                trainingEffect = true
            )
        ),
        QuickEditState(
            status = null,
            activity = Activity(
                id = 1,
                stravaId = 1,
                name = "Morning run",
                type = ActivityType.Running,
                eventType = EventType.Uncategorized,
                date = LocalDateTime.of(2026, 8, 4, 16, 30),
                distance = 5010.0,
                trainingEffect = "Base",
                feel = 50f,
                effort = 50f,
                workoutId = 1,
            ),
            water = 50,
            profile = Profile(
                id = 1,
                name = "Profile 1",
                customWater = true,
                gear = true,
                feelAndEffort = true,
                trainingEffect = true
            )
        )
    )
}