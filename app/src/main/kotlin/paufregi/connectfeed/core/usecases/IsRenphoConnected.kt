package paufregi.connectfeed.core.usecases

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Inject

class IsRenphoConnected @Inject constructor(private val authRepo: AuthRepository) {
    operator fun invoke(): Flow<Boolean> = authRepo.getRenphoToken().map { it != null }
}