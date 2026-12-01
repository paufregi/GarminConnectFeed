package paufregi.connectfeed.presentation.strava

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.core.usecases.ConnectStrava
import paufregi.connectfeed.core.usecases.GetUser
import paufregi.connectfeed.core.utils.failure
import paufregi.connectfeed.presentation.ui.models.Status
import paufregi.connectfeed.presentation.utils.MainDispatcherRule
import paufregi.connectfeed.user

@ExperimentalCoroutinesApi
class StravaViewModelTest {

    private val connectStrava = mockk<ConnectStrava>()
    private val getUser = mockk<GetUser>()

    private lateinit var viewModel: StravaViewModel

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    fun createViewModel() =
        StravaViewModel(getUser, connectStrava)

    @Before
    fun setup(){
        every { getUser() } returns flowOf(user)
    }

    @After
    fun tearDown(){
        verify { getUser() }
        confirmVerified(getUser, connectStrava)
        clearAllMocks()
    }

    @Test
    fun `Initial state`() = runTest {
        viewModel.state.test {
            val state = awaitItem()
            assertThat(state).isEqualTo(Status.Loading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Authorize strava`() = runTest {
        coEvery { connectStrava(any()) } returns Result.success(Unit)

        viewModel.state.test {
            viewModel.authorize("code")
            skipItems(1)
            val state = awaitItem()
            assertThat(state).isEqualTo(Status.Success("Strava linked"))
            cancelAndIgnoreRemainingEvents()
        }

        coVerify { connectStrava("code") }
    }

    @Test
    fun `Authorize strava - failure`() = runTest {
        coEvery { connectStrava(any()) } returns Result.failure("error")

        viewModel.state.test {
            viewModel.authorize("code")
            skipItems(1)
            val state = awaitItem()
            assertThat(state).isEqualTo(Status.Failure("error"))
            cancelAndIgnoreRemainingEvents()
        }

        coVerify { connectStrava("code") }
    }
}