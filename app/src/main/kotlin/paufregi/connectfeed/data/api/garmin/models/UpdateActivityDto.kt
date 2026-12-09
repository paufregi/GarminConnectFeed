package paufregi.connectfeed.data.api.garmin.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import paufregi.connectfeed.core.models.EventType
import paufregi.connectfeed.data.api.garmin.serializers.EventTypeSerializer

@Serializable
data class UpdateActivityDto(
    @SerialName("activityId")
    val id: Long,
    @SerialName("activityName")
    val name: String?,
    @SerialName("description")
    val description: String?,
    @SerialName("eventTypeDTO")
    @Serializable(with = EventTypeSerializer::class)
    val eventType: EventType?,
    @SerialName("metadataDTO")
    val metadata: MetadataDto?,
    @SerialName("summaryDTO")
    val summary: SummaryDto?
) {
    @Serializable
    data class SummaryDto(
        @SerialName("waterConsumed")
        val water: Int?,
        @SerialName("directWorkoutFeel")
        val feel: Float?, // 0.0-25.0-50.0-75.0-100.0
        @SerialName("directWorkoutRpe")
        val effort: Float?, // 10.0-100.0 (step 10.0)
    )

    @Serializable
    data class MetadataDto(
        @SerialName("associatedCourseId")
        val courseId: Long?,
    )
}