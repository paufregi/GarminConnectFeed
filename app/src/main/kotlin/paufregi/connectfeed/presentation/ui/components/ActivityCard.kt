package paufregi.connectfeed.presentation.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import paufregi.connectfeed.core.models.Activity
import paufregi.connectfeed.core.models.ActivityType
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.core.utils.Formatter
import paufregi.connectfeed.presentation.ui.icons.Connect
import paufregi.connectfeed.presentation.ui.icons.Strava
import paufregi.connectfeed.presentation.ui.icons.garmin.FaceHappy
import paufregi.connectfeed.presentation.ui.icons.garmin.FaceNormal
import paufregi.connectfeed.presentation.ui.icons.garmin.FaceSad
import paufregi.connectfeed.presentation.ui.icons.garmin.FaceVeryHappy
import paufregi.connectfeed.presentation.ui.icons.garmin.FaceVerySad
import paufregi.connectfeed.presentation.ui.icons.strava.Logo
import paufregi.connectfeed.presentation.ui.utils.iconFor
import java.time.LocalDateTime

@Preview
@Composable
@ExperimentalMaterial3Api
fun ActivityCard(
    @PreviewParameter(PreviewActivity::class)
    activity: Activity,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    fun feelLabel(value: Float) = when (value) {
        0f -> "very weak"
        25f -> "weak"
        50f -> "normal"
        75f -> "strong"
        100f -> "very strong"
        else -> "unknown"
    }

    fun feelIcon(value: Float) = when (value) {
        0f -> Icons.Connect.FaceVerySad
        25f -> Icons.Connect.FaceSad
        50f -> Icons.Connect.FaceNormal
        75f -> Icons.Connect.FaceHappy
        100f -> Icons.Connect.FaceVeryHappy
        else -> Icons.Default.QuestionMark
    }

    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp)
        ) {
            Icon(
                imageVector = iconFor(activity.type),
                contentDescription = activity.type.toString(),
                modifier = Modifier.size(30.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.padding(1.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Column(modifier = Modifier.weight(1f).padding(1.dp)) {
                        Text(text = activity.name)
                        Text(
                            text = Formatter.localDateTime(activity.date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                        )
                    }
                    activity.stravaId?.let {
                        Icon(
                            imageVector = Icons.Strava.Logo,
                            contentDescription = activity.stravaId.toString(),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        itemVerticalAlignment = Alignment.Bottom
                    ) {
                        if (activity.effort != null || activity.feel != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                activity.effort?.let {
                                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Icon(
                                            imageVector = Icons.Default.Whatshot,
                                            contentDescription = "effort",
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                        Text(
                                            text = "${(it / 10).toInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                                activity.feel?.let {
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Icon(
                                            imageVector = feelIcon(it),
                                            contentDescription = "feel",
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                        Text(
                                            text = feelLabel(it),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                            }
                        }
                        if (activity.workoutId != null || activity.trainingEffect != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                activity.workoutId?.let {
                                    Icon(
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = "workout",
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                    )
                                }
                                activity.trainingEffect?.let {
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Icon(
                                            imageVector = Icons.Default.Insights,
                                            contentDescription = "benefits",
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                        Text(
                                            text = it,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    activity.distance?.let {
                        Text(
                            text = "${Formatter.distance(it)} km",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

class PreviewActivity: PreviewParameterProvider<Activity> {
    override val values = sequenceOf(
        Activity(
            id = 1,
            name = "Morning run",
            type = ActivityType.Running,
            eventType = EventType.Training,
            distance = 14212.5,
            trainingEffect = "anaerobic capacity",
            date = LocalDateTime.of(2025, 1, 2, 3, 4),
            workoutId = 42,
        ),
        Activity(
            id = 1,
            name = "Morning run",
            type = ActivityType.Running,
            eventType = EventType.Training,
            distance = 14212.5,
            trainingEffect = "anaerobic capacity",
            date = LocalDateTime.of(2025, 1, 2, 3, 4),
            workoutId = 42,
            feel = 100f,
            effort = 100f,
        ),
        Activity(
            id = 1,
            name = "Morning run",
            type = ActivityType.Running,
            eventType = EventType.Training,
            distance = 14212.5,
            trainingEffect = "anaerobic capacity",
            date = LocalDateTime.of(2025, 1, 2, 3, 4),
            workoutId = 42,
            stravaId = 99,
        ),
        Activity(
            id = 1,
            name = "Morning run",
            type = ActivityType.Running,
            eventType = EventType.Training,
            distance = 14212.5,
            trainingEffect = "base",
            date = LocalDateTime.of(2025, 1, 2, 3, 4),
            workoutId = 42,
            feel = 100f,
            effort = 20f,
            stravaId = 99,
        ),
        Activity(
            id = 1,
            name = "Morning run",
            type = ActivityType.Running,
            eventType = EventType.Training,
            distance = 14212.5,
            trainingEffect = "anaerobic capacity",
            date = LocalDateTime.of(2025, 1, 2, 3, 4),
            workoutId = 42,
            feel = 100f,
            effort = 100f,
            stravaId = 99,
        ),
    )
}