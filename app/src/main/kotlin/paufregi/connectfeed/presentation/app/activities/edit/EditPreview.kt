package paufregi.connectfeed.presentation.app.activities.edit

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import paufregi.connectfeed.core.models.Activity
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.presentation.ui.models.Status
import java.time.LocalDateTime

class EditPreview: PreviewParameterProvider<EditState> {
    override val values = sequenceOf(
        EditState(
            status = Status.Success("Done"),
            activity = Activity(
                id = 1,
                stravaId = 1,
                name = "Morning run",
                type = ActivityType.Running,
                eventType = EventType.Uncategorized,
                date = LocalDateTime.of(2026, 8, 4, 16, 30),
                distance = 5010.0,
                feel = 50f,
                effort = 50f,
                trainingEffect = "Base",
                workoutId = 1,
            ),
        ),
        EditState(
            status = Status.Failure("Whoops")
        ),
        EditState(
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
            )
        ),
        EditState(
            status = null,
            activity = Activity(
                id = 1,
                stravaId = 1,
                name = "Morning run",
                type = ActivityType.Running,
                eventType = EventType.Uncategorized,
                date = LocalDateTime.of(2026, 8, 4, 16, 30),
                distance = 5010.0,
                feel = 50f,
                effort = 50f,
                trainingEffect = "Base",
                workoutId = 1,
            ),
        ),
    )
}

