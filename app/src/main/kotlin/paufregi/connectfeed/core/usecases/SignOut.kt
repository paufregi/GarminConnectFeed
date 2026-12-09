package paufregi.connectfeed.core.usecases

import paufregi.connectfeed.data.repository.AuthRepository
import paufregi.connectfeed.system.work.SyncJobsScheduler
import javax.inject.Inject

class SignOut @Inject constructor(
    private val authRepo: AuthRepository,
    private val syncJobsScheduler: SyncJobsScheduler,
) {
    suspend operator fun invoke() {
        authRepo.clear()
        syncJobsScheduler.disable()
    }
}
