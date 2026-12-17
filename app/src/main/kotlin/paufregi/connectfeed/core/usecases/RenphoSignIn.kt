package paufregi.connectfeed.core.usecases

import paufregi.connectfeed.core.utils.andThen
import paufregi.connectfeed.core.utils.failure
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.repository.AuthRepository
import javax.inject.Inject

class RenphoSignIn @Inject constructor(
    private val authRepo: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthTokenDto> {
        if (email.isBlank() || password.isBlank()) return Result.failure("Validation error")

        return authRepo.renphoLogin(email, password)
            .andThen { res ->
                res.login?.token?.let {
                    authRepo.getRenphoTimeToken(res.login.id, res.login.token)
                } ?: Result.failure("Login failed")
            }.onSuccess {
                authRepo.saveRenphoToken(it)
            }
    }
}

