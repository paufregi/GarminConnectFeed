package paufregi.connectfeed.core.usecases

import paufregi.connectfeed.core.models.User
import paufregi.connectfeed.core.utils.andThen
import paufregi.connectfeed.core.utils.failure
import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Inject

class RenphoSignIn @Inject constructor(
    private val authRepo: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank() || password.isBlank()) return Result.failure("Validation error")

        return authRepo.renphoLogin(email, password)
            .andThen {
                when (it) {
                    null -> Result.failure(IllegalStateException("Login failed"))
                    else -> Result.success(it)
                }
            }.andThen { user ->
                when (val token = user.token) {
                    null -> Result.failure(IllegalStateException("Missing login token"))
                    else -> authRepo.getRenphoTimeToken(user.id, token)
                        .onSuccess { authRepo.saveRenphoToken(it) }
                        .map { user }
                }
            }.map { user ->
                User(user.id, user.name ?: "Unknown", user.avatar ?: "")
            }
    }
}

