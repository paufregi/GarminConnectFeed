package paufregi.connectfeed.core.models

import java.time.LocalDateTime

data class Activity(
    val id: Long,
    val name: String,
    val type: ActivityType,
    val eventType: EventType? = null,
    val distance: Double? = null,
    val trainingEffect: String? = null,
    val date: LocalDateTime,
    val workoutId: Long? = null,
    val feel: Float? = null,
    val effort: Float? = null,
    val stravaId: Long? = null,
) {
    companion object{
        val EMPTY = Activity(0, "NOPE", ActivityType.Any, EventType.Uncategorized, date = LocalDateTime.MIN)
    }
}
