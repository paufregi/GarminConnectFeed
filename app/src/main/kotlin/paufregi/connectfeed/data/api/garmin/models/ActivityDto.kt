package paufregi.connectfeed.data.api.garmin.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.data.api.garmin.serializers.EventTypeSerializer
import paufregi.connectfeed.data.api.garmin.serializers.IsoLocalDateTimeSerializer
import java.time.LocalDateTime

@Serializable
data class ActivityDto(
    @SerialName("activityId")
    val id: Long,
    @SerialName("activityName")
    val name: String,
    @SerialName("activityTypeDTO")
    val type: ActivityTypeDto,
    @SerialName("eventTypeDTO")
    @Serializable(with = EventTypeSerializer::class)
    val eventType: EventType,
    @SerialName("summaryDTO")
    val summary: SummaryDto,
    @SerialName("metadataDTO")
    val metadata: MetadataDto,
) {
    @Serializable
    data class SummaryDto(
        @SerialName("startTimeLocal")
        @Serializable(with = IsoLocalDateTimeSerializer::class)
        val startTime: LocalDateTime,
        @SerialName("distance")
        val distance: Double?,
        @SerialName("trainingEffectLabel")
        val trainingEffectLabel: String?,
        @SerialName("directWorkoutFeel")
        val feel: Float?,
        @SerialName("directWorkoutRpe")
        val effort: Float?
    )

    @Serializable
    data class MetadataDto(
        @SerialName("associatedWorkoutId")
        val workoutId: Long?,
    )
}