package paufregi.connectfeed.presentation.app.profiles.edit

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.Course
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.core.models.Profile

class ProfilePreview : PreviewParameterProvider<ProfileState> {
    override val values = sequenceOf(
        ProfileState(),
        ProfileState(
            loading = false,
        ),
        ProfileState(
            loading = false,
            profile = Profile(
                id = 1,
                name = "My profile",
                type = ActivityType.Running,
                eventType = EventType.Training,
                course = Course(
                    id = 1,
                    name = "course",
                    distance = 1500.0,
                    type = ActivityType.Running,
                ),
                water = 150,
            ),
        )
    )
}
