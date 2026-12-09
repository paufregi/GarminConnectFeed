package paufregi.connectfeed.core.usecases

import paufregi.connectfeed.core.models.User
import paufregi.connectfeed.data.repository.AuthRepository
import paufregi.connectfeed.system.work.SyncJobsScheduler
import javax.inject.Inject

class SaveUser @Inject constructor(
    private val authRepo: AuthRepository,
    private val syncJobsScheduler: SyncJobsScheduler,
) {
    suspend operator fun invoke(user: User) {
        authRepo.saveUser(user)
        syncJobsScheduler.enable()
    }
}
