package paufregi.connectfeed.core.usecases

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto
import paufregi.connectfeed.data.repository.AuthRepository

class IsRenphoConnectedTest{
    private val repo = mockk<AuthRepository>()
    private lateinit var useCase: IsRenphoConnected

    @Before
    fun setup(){
        useCase = IsRenphoConnected(repo)
    }

    @After
    fun tearDown(){
        confirmVerified(repo)
        clearAllMocks()
    }

    @Test
    fun `Logged in`() = runTest {
        every { repo.getRenphoToken() } returns flowOf(TokenTimeDto(token = "renpho-token"))
        val res = useCase()

        res.test {
            assertThat(awaitItem()).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
        verify { repo.getRenphoToken() }
    }

    @Test
    fun `Not logged in - no token`() = runTest {
        every { repo.getRenphoToken() } returns flowOf(null)
        val res = useCase()

        res.test {
            assertThat(awaitItem()).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
        verify { repo.getRenphoToken() }
    }
}
