package com.example.pacefuly.feature.taskbreaker

import app.cash.turbine.test
import com.example.pacefuly.feature.premium.data.PremiumStore
import com.example.pacefuly.feature.taskbreaker.data.BreakdownResponse
import com.example.pacefuly.feature.taskbreaker.data.StepDto
import com.example.pacefuly.feature.taskbreaker.data.SubBreakdownResponse
import com.example.pacefuly.feature.taskbreaker.data.TaskBreakerException
import com.example.pacefuly.feature.taskbreaker.data.TaskBreakerRepository
import com.example.pacefuly.feature.taskbreaker.data.TaskPlanStore
import com.example.pacefuly.feature.vault.data.RewardSource
import com.example.pacefuly.feature.vault.data.VaultStore
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskBreakerViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<TaskBreakerRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        PremiumStore.clear()
        VaultStore.clear()
        TaskPlanStore.clear()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = TaskBreakerViewModel(repository)

    private fun successResponse(): BreakdownResponse = BreakdownResponse(
        allowed = true,
        title = "Belajar",
        steps = listOf(
            StepDto(title = "Baca bab 1", duration = 10),
            StepDto(title = "Latihan soal", duration = 15),
        ),
        encouragement = "Semangat!",
    )

    @Test
    fun submitSuccessShowsStepsAndConsumesOneAiAction() {
        coEvery { repository.breakdown("belajar") } returns Result.success(successResponse())
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("belajar"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        val result = state.result as BreakdownResult.Success
        assertEquals("Belajar", result.title)
        assertEquals(2, result.steps.size)
        assertEquals("Baca bab 1", result.steps.first().title)
        assertFalse(state.isSubmitting)
        assertNull(state.error)
        assertFalse(state.paywall)
        assertEquals(4, PremiumStore.remainingAiActions())
    }

    @Test
    fun submitFailureShowsErrorWithoutConsumingQuota() {
        coEvery { repository.breakdown(any()) } returns
            Result.failure(TaskBreakerException("Server AI mati"))
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("belajar"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Server AI mati", state.error)
        assertNull(state.result)
        assertFalse(state.isSubmitting)
        assertFalse(state.paywall)
        assertEquals(5, PremiumStore.remainingAiActions())
    }

    @Test
    fun submitBlockedWhenAiQuotaExhausted() {
        repeat(5) { PremiumStore.consumeAiAction() }
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("belajar"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.paywall)
        assertTrue(state.error.orEmpty().contains("Kuota AI Task Breaker"))
        assertNull(state.result)
        coVerify(exactly = 0) { repository.breakdown(any()) }
    }

    @Test
    fun refusalStillConsumesQuotaAndShowsReason() {
        coEvery { repository.breakdown(any()) } returns Result.success(
            BreakdownResponse(allowed = false, reason = "Itu bukan tugas"),
        )
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("jalan-jalan"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.uiState.value.result as BreakdownResult.Refused
        assertEquals("Itu bukan tugas", result.reason)
        assertEquals(4, PremiumStore.remainingAiActions())
    }

    @Test
    fun expandingStepFetchesSubStepsAndConsumesQuota() {
        coEvery { repository.breakdown(any()) } returns Result.success(successResponse())
        coEvery { repository.breakdownSub(any(), any(), any()) } returns Result.success(
            SubBreakdownResponse(
                allowed = true,
                subSteps = listOf(StepDto(title = "Buka buku", duration = 2)),
            ),
        )
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("belajar"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(4, PremiumStore.remainingAiActions())

        viewModel.onEvent(TaskBreakerEvent.ToggleStep(0))
        dispatcher.scheduler.advanceUntilIdle()

        val success = viewModel.uiState.value.result as BreakdownResult.Success
        val step = success.steps.first()
        assertTrue(step.isExpanded)
        assertEquals(1, step.subSteps?.size)
        assertEquals("Buka buku", step.subSteps?.first()?.title)
        assertNull(step.subError)
        assertEquals(3, PremiumStore.remainingAiActions())
        coVerify(exactly = 1) { repository.breakdownSub("belajar", "Baca bab 1", "") }
    }

    @Test
    fun expandingStepBlockedWhenQuotaExhausted() {
        coEvery { repository.breakdown(any()) } returns Result.success(successResponse())
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("belajar"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        repeat(4) { PremiumStore.consumeAiAction() }

        viewModel.onEvent(TaskBreakerEvent.ToggleStep(0))
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        val step = (state.result as BreakdownResult.Success).steps.first()
        assertTrue(state.paywall)
        assertTrue(step.subError.orEmpty().contains("Kuota AI Task Breaker"))
        assertNull(step.subSteps)
        coVerify(exactly = 0) { repository.breakdownSub(any(), any(), any()) }
    }

    @Test
    fun completingAllStepsAwardsRewardAndClearsActivePlan() {
        coEvery { repository.breakdown(any()) } returns Result.success(
            BreakdownResponse(
                allowed = true,
                title = "Tugas kecil",
                steps = listOf(StepDto(title = "Baca", duration = 5)),
            ),
        )
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("baca"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.onEvent(TaskBreakerEvent.StartFocus)
        viewModel.onEvent(TaskBreakerEvent.ToggleStepDone(0))

        val state = viewModel.uiState.value
        assertTrue(state.focus.isComplete)
        val reward = state.reward
        assertNotNull(reward)
        assertEquals(RewardSource.TaskComplete, reward?.source)
        assertTrue(VaultStore.state.value.xp >= 45)
        assertNull(TaskPlanStore.active.value)
    }

    @Test
    fun resetClearsTaskState() {
        coEvery { repository.breakdown(any()) } returns Result.success(successResponse())
        val viewModel = createViewModel()

        viewModel.onEvent(TaskBreakerEvent.TaskChanged("belajar"))
        viewModel.onEvent(TaskBreakerEvent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.result)

        viewModel.onEvent(TaskBreakerEvent.Reset)

        val state = viewModel.uiState.value
        assertEquals("", state.task)
        assertNull(state.result)
        assertNull(state.error)
        assertFalse(state.showFocus)
        assertFalse(state.paywall)
    }

    @Test
    fun taskChangedEmitsUpdatedStateAndClearsPaywall() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            val initial = awaitItem()
            assertEquals("", initial.task)
            assertFalse(initial.paywall)

            viewModel.onEvent(TaskBreakerEvent.TaskChanged("Belajar matematika"))
            val updated = awaitItem()
            assertEquals("Belajar matematika", updated.task)
            assertNull(updated.error)
            assertFalse(updated.paywall)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
