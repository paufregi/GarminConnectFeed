package paufregi.connectfeed.core.usecases

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import paufregi.connectfeed.core.utils.failure
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.repository.AuthRepository
import kotlin.time.Instant

class RenphoSignInTest {
    private val authRepo = mockk<AuthRepository>()
    private lateinit var useCase: RenphoSignIn

    private val email = "user@example.com"
    private val password = "pass"
    private val loginToken = "renpho-token"
    private val login = UserDto(id = 101L, token = loginToken)
    private val tokenTime = AuthTokenDto(
        userId = 101L,
        token = loginToken,
        issuedAt = Instant.parse("2025-01-01T00:00:00Z"),
        expiresAt = Instant.parse("2025-01-02T00:00:00Z"),
    )

    @Before
    fun setup() {
        useCase = RenphoSignIn(authRepo)
    }

    @After
    fun tearDown() {
        confirmVerified(authRepo)
        clearAllMocks()
    }

    @Test
    fun `Sign in`() = runTest {
        coEvery { authRepo.renphoLogin(any(), any()) } returns
            Result.success(LoginResponseDto(login = login))
        coEvery { authRepo.getRenphoTimeToken(any(), any()) } returns Result.success(tokenTime)
        coEvery { authRepo.saveRenphoToken(any()) } returns Unit

        val res = useCase(email, password)

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(tokenTime)
        coVerify {
            authRepo.renphoLogin(email, password)
            authRepo.getRenphoTimeToken(login.id, loginToken)
            authRepo.saveRenphoToken(tokenTime)
        }
    }

    @Test
    fun `Validation fail - no email`() = runTest {
        val res = useCase("", password)

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).isEqualTo("Validation error")
    }

    @Test
    fun `Validation fail - no password`() = runTest {
        val res = useCase(email, "")

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).isEqualTo("Validation error")
    }

    @Test
    fun `Validation fail - no email and password`() = runTest {
        val res = useCase("", "")

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).isEqualTo("Validation error")
    }

    @Test
    fun `Failure - failed login`() = runTest {
        coEvery { authRepo.renphoLogin(any(), any()) } returns Result.failure("Couldn't login")

        val res = useCase(email, password)

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).isEqualTo("Couldn't login")
        coVerify { authRepo.renphoLogin(email, password) }
    }

    @Test
    fun `Failure - missing login details`() = runTest {
        coEvery { authRepo.renphoLogin(any(), any()) } returns Result.success(LoginResponseDto())

        val res = useCase(email, password)

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).isEqualTo("Login failed")
        coVerify { authRepo.renphoLogin(email, password) }
    }

    @Test
    fun `Failure - missing login token`() = runTest {
        coEvery { authRepo.renphoLogin(any(), any()) } returns
            Result.success(LoginResponseDto(login = UserDto(id = 101L)))

        val res = useCase(email, password)

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).isEqualTo("Login failed")
        coVerify { authRepo.renphoLogin(email, password) }
    }

    @Test
    fun `Failure - fetch token time`() = runTest {
        coEvery { authRepo.renphoLogin(any(), any()) } returns
            Result.success(LoginResponseDto(login = login))
        coEvery { authRepo.getRenphoTimeToken(any(), any()) } returns Result.failure("Couldn't fetch token")

        val res = useCase(email, password)

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).isEqualTo("Couldn't fetch token")
        coVerify {
            authRepo.renphoLogin(email, password)
            authRepo.getRenphoTimeToken(login.id, loginToken)
        }
    }
}
