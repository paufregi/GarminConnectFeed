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

class SignOutTest{
    private val authRepo = mockk<AuthRepository>()
    private val syncJobsScheduler = mockk<SyncJobsScheduler>()
    private lateinit var useCase: SignOut

    @Before
    fun setup(){
        useCase = SignOut(authRepo, syncJobsScheduler)
    }

    @After
    fun tearDown(){
        confirmVerified(authRepo, syncJobsScheduler)
        clearAllMocks()
    }

    @Test
    fun `Sign out`() = runTest {
        coEvery { authRepo.clear() } returns Unit
        every { syncJobsScheduler.disable() } returns Unit
        useCase()

        coVerify { authRepo.clear() }
        verify { syncJobsScheduler.disable() }
    }
}
