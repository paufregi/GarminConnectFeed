package paufregi.connectfeed.core.usecases

import paufregi.connectfeed.core.models.Activity
import paufregi.connectfeed.core.utils.Formatter
import paufregi.connectfeed.data.repository.GarminRepository
import javax.inject.Inject

class GetActivity @Inject constructor(
    private val garminRepo: GarminRepository,
) {
    suspend operator fun invoke(garminId: Long, stravaId: Long?): Result<Activity> =
        garminRepo.getActivity(garminId)
            .map { dto ->
                Activity(
                    id = dto.id,
                    name = dto.name,
                    type = dto.type.type,
                    eventType = dto.eventType,
                    distance = dto.summary.distance?.takeIf { it > 0 },
                    trainingEffect = Formatter.trainingEffect(dto.summary.trainingEffectLabel),
                    date = dto.summary.startTime,
                    workoutId = dto.metadata.workoutId,
                    feel = dto.summary.feel?.takeIf { it > 0 },
                    effort = dto.summary.effort?.takeIf { it > 0 },
                    stravaId = stravaId,
                )
            }
}