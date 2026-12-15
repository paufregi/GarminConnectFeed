package paufregi.connectfeed.core.usecases

import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import paufregi.connectfeed.data.repository.AuthRepository

class DisconnectRenphoTest {
    private val authRepo = mockk<AuthRepository>()
    private lateinit var useCase: DisconnectRenpho

    @Before
    fun setup() {
        useCase = DisconnectRenpho(authRepo)
    }

    @After
    fun tearDown() {
        confirmVerified(authRepo)
        clearAllMocks()
    }

    @Test
    fun `Sign out`() = runTest {
        coEvery { authRepo.clearRenpho() } returns Unit

        useCase()

        coVerify { authRepo.clearRenpho() }
    }
}
