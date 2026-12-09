package paufregi.connectfeed.system.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import paufregi.connectfeed.core.usecases.SyncGear

@HiltWorker
class SyncGearWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val syncGear: SyncGear,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result =
        syncGear().fold(
            onSuccess = { Result.success() },
            onFailure = { Result.failure() },
        )

    companion object {
        const val WORK_NAME = "sync-gear-periodic-work"
    }
}
