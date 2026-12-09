package paufregi.connectfeed.presentation.app.settings

import android.net.Uri
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.core.models.Release
import paufregi.connectfeed.core.models.User
import paufregi.connectfeed.core.models.Version
import paufregi.connectfeed.core.usecases.DisconnectStrava
import paufregi.connectfeed.core.usecases.GetLatestRelease
import paufregi.connectfeed.core.usecases.GetUser
import paufregi.connectfeed.core.usecases.IsStravaConnected
import paufregi.connectfeed.core.usecases.RefreshUser
import paufregi.connectfeed.core.usecases.SignOut
import paufregi.connectfeed.core.utils.failure
import paufregi.connectfeed.presentation.ui.components.NotificationManager
import paufregi.connectfeed.presentation.utils.MainDispatcherRule
import paufregi.connectfeed.system.update.Downloader

@ExperimentalCoroutinesApi
class SettingsViewModelTest {

    private val getUser = mockk<GetUser>()
    private val refreshUser = mockk<RefreshUser>()
    private val signOut = mockk<SignOut>()
    private val isStravaConnected = mockk<IsStravaConnected>()
    private val disconnectStrava = mockk<DisconnectStrava>()
    private val stravaAuthUri = mockk<Uri>()
    private val getLatestRelease = mockk<GetLatestRelease>()
    private val notification = mockk<NotificationManager>(relaxed = true)
    private val downloader = mockk<Downloader>()

    private val user = User(1, "user", "url")
    private val currentVersion = "1.2.3"
    private val release = Release(
        version = Version(1, 2, 3),
        downloadUrl = "http://example.com/app.apk"
    )

    private lateinit var viewModel: SettingsViewModel

    fun createViewModel() =
        SettingsViewModel(
            getUser,
            isStravaConnected,
            getLatestRelease,
            refreshUser,
            signOut,
            disconnectStrava,
            notification,
            downloader,
            currentVersion,
            stravaAuthUri
        )

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Before
    fun setup(){
        coEvery { getUser() } returns flowOf(user)
    }

    @After
    fun tearDown(){
        verify {
            getUser()
            isStravaConnected()
        }
        confirmVerified(getUser, refreshUser, signOut, isStravaConnected, disconnectStrava, stravaAuthUri, getLatestRelease, downloader)
        clearAllMocks()
    }

    @Test
    fun `Initial state`() = runTest {
        every { isStravaConnected() } returns flowOf(true)
        coEvery { getLatestRelease() } returns Result.success(release)

        viewModel = createViewModel()

        viewModel.state.test {
            val state = awaitItem()
            assertThat(state.loading).isFalse()
            assertThat(state.updating).isFalse()
            assertThat(state.user).isEqualTo(user)
            assertThat(state.hasStrava).isTrue()
            assertThat(state.currentVersion).isEqualTo(Version.parse(currentVersion))
            assertThat(state.latestRelease).isEqualTo(release)
            cancelAndIgnoreRemainingEvents()
        }
        coVerify { getLatestRelease() }
    }

    @Test
    fun `Initial state - no strava`() = runTest {
        every { isStravaConnected() } returns flowOf(false)
        coEvery { getLatestRelease() } returns Result.success(release)

        viewModel = createViewModel()

        viewModel.state.test {
            val state = awaitItem()
            assertThat(state.loading).isFalse()
            assertThat(state.updating).isFalse()
            assertThat(state.user).isEqualTo(user)
            assertThat(state.hasStrava).isFalse()
            assertThat(state.currentVersion).isEqualTo(Version.parse(currentVersion))
            assertThat(state.latestRelease).isEqualTo(release)
            cancelAndIgnoreRemainingEvents()
        }

        verify {
            getUser()
            isStravaConnected()
        }
        coVerify { getLatestRelease() }
    }

    @Test
    fun `Initial state - fail to load latest release`() = runTest {
        every { isStravaConnected() } returns flowOf(false)
        coEvery { getLatestRelease() } returns Result.failure("error")

        viewModel = createViewModel()

        viewModel.state.test {
            val state = awaitItem()
            assertThat(state.loading).isFalse()
            assertThat(state.updating).isFalse()
            assertThat(state.user).isEqualTo(user)
            assertThat(state.hasStrava).isFalse()
            assertThat(state.currentVersion).isEqualTo(Version.parse(currentVersion))
            assertThat(state.latestRelease).isNull()
            cancelAndIgnoreRemainingEvents()
        }

        coVerify { getLatestRelease() }
    }

    @Test
    fun `Refresh user`() = runTest {
        val result = CompletableDeferred<Result<Unit>>()
        coEvery { refreshUser() } coAnswers { result.await() }
        every { isStravaConnected() } returns flowOf(true)
        coEvery { getLatestRelease() } returns Result.success(release)

        viewModel = createViewModel()

        viewModel.state.test {
            expectMostRecentItem()

            viewModel.onAction(SettingsAction.RefreshUser)
            assertThat(awaitItem().loading).isTrue()
            result.complete(Result.success(Unit))
            assertThat(awaitItem().loading).isFalse()
            cancelAndIgnoreRemainingEvents()
        }

        coVerify {
            refreshUser()
            getLatestRelease()
        }
    }

    @Test
    fun `Sign out`() = runTest {
        val result = CompletableDeferred<Unit>()
        coEvery { signOut() } coAnswers { result.await() }
        every { isStravaConnected() } returns flowOf(true)
        coEvery { getLatestRelease() } returns Result.success(release)

        viewModel = createViewModel()

        viewModel.state.test {
            expectMostRecentItem()
            viewModel.onAction(SettingsAction.SignOut)
            assertThat(awaitItem().loading).isTrue()
            result.complete(Unit)
            assertThat(awaitItem().loading).isFalse()
            cancelAndIgnoreRemainingEvents()
        }

        coVerify {
            signOut()
            getLatestRelease()
        }
    }

    @Test
    fun `Sign out Strava`() = runTest {
        val result = CompletableDeferred<Unit>()
        coEvery { disconnectStrava() } coAnswers { result.await() }
        every { isStravaConnected() } returns flowOf(true)
        coEvery { getLatestRelease() } returns Result.success(release)

        viewModel = createViewModel()

        viewModel.state.test {
            expectMostRecentItem()
            viewModel.onAction(SettingsAction.StravaDisconnect)
            assertThat(awaitItem().loading).isTrue()
            result.complete(Unit)
            assertThat(awaitItem().loading).isFalse()
            cancelAndIgnoreRemainingEvents()
        }

        coVerify {
            disconnectStrava()
            getLatestRelease()
        }
    }

    @Test
    fun `Update action`() = runTest {
        coEvery { disconnectStrava() } returns Unit
        every { isStravaConnected() } returns flowOf(true)
        coEvery { getLatestRelease() } returns Result.success(release)
        coEvery { downloader.downloadApk(any()) } returns Result.success(Unit)

        viewModel = createViewModel()

        viewModel.state.test {
            expectMostRecentItem()
            viewModel.onAction(SettingsAction.Update)
            assertThat(awaitItem().updating).isTrue()
            cancelAndIgnoreRemainingEvents()
        }

        coVerify {
            downloader.downloadApk(release)
            getLatestRelease()
        }
    }
}