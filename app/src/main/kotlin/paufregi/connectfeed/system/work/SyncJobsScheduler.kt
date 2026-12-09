package paufregi.connectfeed.system.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncJobsScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun enable() {
        schedule<SyncGearWorker>(SyncGearWorker.WORK_NAME)
        schedule<RefreshUserWorker>(RefreshUserWorker.WORK_NAME)
    }

    fun disable() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(SyncGearWorker.WORK_NAME)
        workManager.cancelUniqueWork(RefreshUserWorker.WORK_NAME)
    }

    private inline fun <reified T : ListenableWorker> schedule(workName: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<T>(
            repeatInterval = 1,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }
}

