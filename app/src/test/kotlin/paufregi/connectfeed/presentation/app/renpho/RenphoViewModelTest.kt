package paufregi.connectfeed.presentation.app.renpho

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.core.usecases.RenphoSignIn
import paufregi.connectfeed.core.utils.failure
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto
import paufregi.connectfeed.presentation.ui.models.Status
import paufregi.connectfeed.presentation.utils.MainDispatcherRule

@ExperimentalCoroutinesApi
class RenphoViewModelTest {

    private val signIn = mockk<RenphoSignIn>()
    private val username = "test-username"
    private val password = "test-password"

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @After
    fun tearDown() {
        confirmVerified(signIn)
        clearAllMocks()
    }

    @Test
    fun `Initial state`() = runTest {
        val viewModel = RenphoViewModel(signIn)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Set username`() = runTest {
        val viewModel = RenphoViewModel(signIn)
        val initialState = RenphoState(password = password, users = listOf(1L), user = 1L, showPassword = true)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            viewModel.injectState(initialState)
            assertThat(awaitItem()).isEqualTo(initialState)

            viewModel.onAction(RenphoAction.SetUsername(username))

            assertThat(awaitItem()).isEqualTo(initialState.copy(username = username))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Set password`() = runTest {
        val viewModel = RenphoViewModel(signIn)
        val initialState = RenphoState(username = username, users = listOf(1L), user = 1L, showPassword = true)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            viewModel.injectState(initialState)
            assertThat(awaitItem()).isEqualTo(initialState)

            viewModel.onAction(RenphoAction.SetPassword(password))

            assertThat(awaitItem()).isEqualTo(initialState.copy(password = password))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Show and hide password`() = runTest {
        val viewModel = RenphoViewModel(signIn)
        val initialState = RenphoState(username = username, password = password)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            viewModel.injectState(initialState)
            assertThat(awaitItem()).isEqualTo(initialState)

            viewModel.onAction(RenphoAction.ShowPassword(true))
            assertThat(awaitItem()).isEqualTo(initialState.copy(showPassword = true))

            viewModel.onAction(RenphoAction.ShowPassword(false))
            assertThat(awaitItem()).isEqualTo(initialState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Reset`() = runTest {
        val viewModel = RenphoViewModel(signIn)
        val initialState = RenphoState(
            status = Status.Failure("error"),
            username = username,
            password = password,
            users = listOf(1L, 2L),
            user = 1L,
            showPassword = true,
        )

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            viewModel.injectState(initialState)
            assertThat(awaitItem()).isEqualTo(initialState)

            viewModel.onAction(RenphoAction.Reset)

            assertThat(awaitItem()).isEqualTo(RenphoState())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Sign in - success`() = runTest {
        val signInResult = CompletableDeferred<Result<TokenTimeDto>>()
        coEvery { signIn(any(), any()) } coAnswers { signInResult.await() }
        val viewModel = RenphoViewModel(signIn)
        val initialState = RenphoState(username = username, password = password, users = listOf(1L), user = 1L, showPassword = true)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            viewModel.injectState(initialState)
            assertThat(awaitItem()).isEqualTo(initialState)

            viewModel.onAction(RenphoAction.SignIn)

            assertThat(awaitItem()).isEqualTo(initialState.copy(status = Status.Loading))
            signInResult.complete(Result.success(TokenTimeDto(userId = 2L)))
            assertThat(awaitItem()).isEqualTo(initialState.copy(status = Status.Success()))
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { signIn(username, password) }
    }

    @Test
    fun `Sign in - failure`() = runTest {
        val signInResult = CompletableDeferred<Result<TokenTimeDto>>()
        coEvery { signIn(any(), any()) } coAnswers { signInResult.await() }
        val viewModel = RenphoViewModel(signIn)
        val initialState = RenphoState(username = username, password = password, users = listOf(1L), user = 1L, showPassword = true)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            viewModel.injectState(initialState)
            assertThat(awaitItem()).isEqualTo(initialState)

            viewModel.onAction(RenphoAction.SignIn)

            assertThat(awaitItem()).isEqualTo(initialState.copy(status = Status.Loading))
            signInResult.complete(Result.failure("error"))
            assertThat(awaitItem()).isEqualTo(initialState.copy(status = Status.Failure("error")))
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { signIn(username, password) }
    }

    @Test
    fun `Sign in - failure without message`() = runTest {
        val signInResult = CompletableDeferred<Result<TokenTimeDto>>()
        coEvery { signIn(any(), any()) } coAnswers { signInResult.await() }
        val viewModel = RenphoViewModel(signIn)
        val initialState = RenphoState(username = username, password = password)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(RenphoState())
            viewModel.injectState(initialState)
            assertThat(awaitItem()).isEqualTo(initialState)

            viewModel.onAction(RenphoAction.SignIn)

            assertThat(awaitItem()).isEqualTo(initialState.copy(status = Status.Loading))
            signInResult.complete(Result.failure(Exception()))
            assertThat(awaitItem()).isEqualTo(
                initialState.copy(status = Status.Failure("Something went wrong: unknown error"))
            )
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { signIn(username, password) }
    }
}
