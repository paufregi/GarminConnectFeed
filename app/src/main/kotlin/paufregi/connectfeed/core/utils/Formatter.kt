package paufregi.connectfeed.core.utils

import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatter {
    val dateTimeForFilename = { zoneId: ZoneId ->
        DateTimeFormatter
            .ofPattern("yyyyMMdd_HHmmss")
            .withZone(zoneId)
    }

    val dateTimeForImport = { locale: Locale -> SimpleDateFormat("yyyy.MM.dd HH:mm:ss", locale) }

    fun localDateTime(
        datetime: LocalDateTime,
        today: LocalDateTime = LocalDateTime.now(),
    ): String {
        val yesterday = today.minusDays(1)
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        return when {
            datetime.toLocalDate() == today.toLocalDate() -> "Today ${datetime.format(timeFormatter)}"
            datetime.toLocalDate() == yesterday.toLocalDate() -> "Yesterday ${datetime.format(timeFormatter)}"
            else -> datetime.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))
        }
    }

    fun distance(distance: Double): String =
        "%,.2f".format(Locale.getDefault(), distance / 1000)

    fun distance(distance: Int): String =
        "%,d".format(Locale.getDefault(), distance / 1000)

    fun trainingEffect(trainingEffect: String?): String? =
        trainingEffect?.let {
            val label = when (it) {
                "SPEED" -> "sprint"
                "ANAEROBIC_CAPACITY" -> "anaerobic capacity"
                "LACTATE_THRESHOLD" -> "threshold"
                "AEROBIC_BASE" -> "base"
                "UNKNOWN" -> null
                else -> it
            }
            return label?.lowercase()?.vo2max()
        }

    fun garminDescription(workout: String?) =
        workout?.let { "Workout: ${it.lowercase().vo2max()}" }

    fun stravaDescription(
        description: String?,
        trainingEffect: String?,
        workout: String?,
    ): String? =
        if (description == null && workout == null && trainingEffect == null)
            null
        else
            buildList {
                description?.let {
                    add(it)
                    if (workout != null || trainingEffect != null) add("")
                }

                workout?.let { add("Workout: ${it.lowercase().vo2max()}") }
                trainingEffect?.let { add("Benefit: $it") }
            }.joinToString("\n")
}