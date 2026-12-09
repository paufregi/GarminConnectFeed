package paufregi.connectfeed.system.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import paufregi.connectfeed.core.usecases.RefreshUser

@HiltWorker
class RefreshUserWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val refreshUser: RefreshUser,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result =
        refreshUser().fold(
            onSuccess = { Result.success() },
            onFailure = { Result.failure() },
        )

    companion object {
        const val WORK_NAME = "refresh-user-periodic-work"
    }
}

