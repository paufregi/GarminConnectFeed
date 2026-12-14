package paufregi.connectfeed.core.usecases

import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Inject

class RenphoSignOut @Inject constructor(
    private val authRepo: AuthRepository,
) {
    suspend operator fun invoke() = authRepo.clearRenpho()
}