package paufregi.connectfeed.core.usecases

import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import paufregi.connectfeed.data.repository.AuthRepository
import paufregi.connectfeed.system.work.SyncJobsScheduler
import paufregi.connectfeed.user

class SaveUserTest {
    private val authRepo = mockk<AuthRepository>()
    private val syncJobsScheduler = mockk<SyncJobsScheduler>()
    private lateinit var useCase: SaveUser

    @Before
    fun setup() {
        useCase = SaveUser(authRepo, syncJobsScheduler)
    }

    @After
    fun tearDown() {
        confirmVerified(authRepo, syncJobsScheduler)
        clearAllMocks()
    }

    @Test
    fun `Save user`() = runTest {
        coEvery { authRepo.saveUser(user) } returns Unit
        every { syncJobsScheduler.enable() } returns Unit

        useCase(user)

        coVerify { authRepo.saveUser(user) }
        verify { syncJobsScheduler.enable() }
    }
}
