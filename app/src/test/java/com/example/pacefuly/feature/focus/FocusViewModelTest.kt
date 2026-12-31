package com.example.pacefuly.feature.focus

import android.app.Application
import app.cash.turbine.test
import com.example.pacefuly.feature.focus.data.FocusSessionStore
import com.example.pacefuly.feature.focus.data.SavedFocusSession
import com.example.pacefuly.feature.premium.data.PremiumStore
import com.example.pacefuly.feature.vault.data.RewardSource
import com.example.pacefuly.feature.vault.data.VaultStore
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
class FocusViewModelTest {

    private val application = mockk<Application>(relaxed = true)

    private class FakeSessionStore(
        var saved: SavedFocusSession? = null,
    ) : FocusSessionStore {
        var clearCalls = 0

        override fun load(): SavedFocusSession? = saved

        override fun save(session: SavedFocusSession) {
            saved = session
        }

        override fun clear() {
            saved = null
            clearCalls++
        }
    }

    private class FakeTimerController : FocusTimerController {
        data class StartCall(val endAtMillis: Long, val minutes: Int)

        val starts = mutableListOf<StartCall>()
        var stops = 0

        override fun start(endAtMillis: Long, minutes: Int) {
            starts += StartCall(endAtMillis, minutes)
        }

        override fun stop() {
            stops++
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        PremiumStore.clear()
        VaultStore.clear()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        store: FakeSessionStore = FakeSessionStore(),
        controller: FakeTimerController = FakeTimerController(),
    ) = FocusViewModel(application, store, controller)

    private fun savedSession(
        phase: FocusPhase = FocusPhase.Running,
        endAtMillis: Long = 0L,
        remainingSeconds: Int = 1500,
        totalSeconds: Int = 1500,
        cyclesCompleted: Int = 0,
    ) = SavedFocusSession(
        phase = phase.name,
        duration = FocusDuration.Classic.name,
        customMinutes = FocusDuration.Custom.minutes,
        totalSeconds = totalSeconds,
        remainingSeconds = remainingSeconds,
        endAtMillis = endAtMillis,
        ambient = AmbientSound.None.name,
        softAnimations = true,
        hapticOnEnd = false,
        cyclesCompleted = cyclesCompleted,
        completedMinutes = 0,
        hasInteracted = true,
    )

    @Test
    fun startsSessionPersistsEndAtAndStartsService() {
        val store = FakeSessionStore()
        val controller = FakeTimerController()
        val viewModel = createViewModel(store, controller)
        val before = System.currentTimeMillis()

        viewModel.onEvent(FocusEvent.Start)

        val state = viewModel.uiState.value
        assertEquals(FocusPhase.Running, state.phase)
        assertEquals(FocusDuration.Classic.minutes * 60, state.remainingSeconds)
        assertEquals(FocusDuration.Classic.minutes * 60, state.totalSeconds)

        val saved = store.saved
        assertNotNull(saved)
        assertEquals(FocusPhase.Running.name, saved?.phase)
        assertEquals(1500, saved?.totalSeconds)

        val call = controller.starts.single()
        assertEquals(25, call.minutes)
        assertTrue(call.endAtMillis >= before + 25 * 60 * 1000L)
        assertEquals(call.endAtMillis, saved?.endAtMillis)

        viewModel.onEvent(FocusEvent.Reset)
    }

    @Test
    fun pauseStopsServiceAndPersistsPausedState() {
        val store = FakeSessionStore()
        val controller = FakeTimerController()
        val viewModel = createViewModel(store, controller)

        viewModel.onEvent(FocusEvent.Start)
        viewModel.onEvent(FocusEvent.Pause)

        val state = viewModel.uiState.value
        assertEquals(FocusPhase.Paused, state.phase)
        assertEquals(state.remainingSeconds, store.saved?.remainingSeconds)
        assertEquals(FocusPhase.Paused.name, store.saved?.phase)
        assertEquals(0L, store.saved?.endAtMillis)
        assertEquals(1, controller.stops)
    }

    @Test
    fun resumeRestartsServiceAndPersistsRunningState() {
        val store = FakeSessionStore()
        val controller = FakeTimerController()
        val viewModel = createViewModel(store, controller)

        viewModel.onEvent(FocusEvent.Start)
        viewModel.onEvent(FocusEvent.Pause)
        viewModel.onEvent(FocusEvent.Resume)

        assertEquals(FocusPhase.Running, viewModel.uiState.value.phase)
        assertEquals(2, controller.starts.size)
        assertEquals(FocusPhase.Running.name, store.saved?.phase)
        assertTrue((store.saved?.endAtMillis ?: 0L) > System.currentTimeMillis())

        viewModel.onEvent(FocusEvent.Reset)
    }

    @Test
    fun restoresPausedSessionOnInit() {
        val store = FakeSessionStore(
            savedSession(
                phase = FocusPhase.Paused,
                remainingSeconds = 900,
                cyclesCompleted = 1,
            ),
        )
        val controller = FakeTimerController()

        val viewModel = createViewModel(store, controller)

        val state = viewModel.uiState.value
        assertEquals(FocusPhase.Paused, state.phase)
        assertEquals(900, state.remainingSeconds)
        assertEquals(1500, state.totalSeconds)
        assertEquals(1, state.cyclesCompleted)
        assertTrue(controller.starts.isEmpty())
    }

    @Test
    fun restoresRunningSessionUsingEndAtMillis() {
        val endAt = System.currentTimeMillis() + 10_000L
        val store = FakeSessionStore(
            savedSession(phase = FocusPhase.Running, endAtMillis = endAt, remainingSeconds = 1500),
        )
        val controller = FakeTimerController()

        val viewModel = createViewModel(store, controller)

        val state = viewModel.uiState.value
        assertEquals(FocusPhase.Running, state.phase)
        assertTrue(state.remainingSeconds in 9..10)
        assertEquals(endAt, controller.starts.single().endAtMillis)
        assertNotNull(store.saved)

        viewModel.onEvent(FocusEvent.Reset)
    }

    @Test
    fun restoresExpiredRunningSessionAsCompleteWithReward() {
        VaultStore.clear()
        val store = FakeSessionStore(
            savedSession(
                phase = FocusPhase.Running,
                endAtMillis = System.currentTimeMillis() - 5_000L,
                remainingSeconds = 60,
            ),
        )
        val controller = FakeTimerController()

        val viewModel = createViewModel(store, controller)

        val state = viewModel.uiState.value
        assertEquals(FocusPhase.Complete, state.phase)
        assertEquals(0, state.remainingSeconds)
        assertEquals(1, state.cyclesCompleted)
        assertEquals(25, state.completedMinutes)
        assertEquals(RewardSource.FocusSession, state.reward?.source)
        assertNull(store.saved)
        assertTrue(controller.stops >= 1)
        assertTrue(VaultStore.state.value.xp >= 25)
    }

    @Test
    fun resetClearsStoredSessionAndStopsService() {
        val store = FakeSessionStore()
        val controller = FakeTimerController()
        val viewModel = createViewModel(store, controller)

        viewModel.onEvent(FocusEvent.Start)
        viewModel.onEvent(FocusEvent.Reset)

        val state = viewModel.uiState.value
        assertEquals(FocusPhase.Setup, state.phase)
        assertEquals(FocusDuration.Classic.minutes * 60, state.remainingSeconds)
        assertNull(store.saved)
        assertTrue(controller.stops >= 1)
    }

    @Test
    fun sensoryPreferenceSetsDefaultHapticOff() {
        val viewModel = createViewModel()

        assertFalse(viewModel.uiState.value.hapticOnEnd)

        viewModel.onEvent(FocusEvent.ToggleHaptic)
        assertTrue(viewModel.uiState.value.hapticOnEnd)
    }

    @Test
    fun customDurationEmitsUpdatedState() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(FocusDuration.Classic, awaitItem().duration)

            viewModel.onEvent(FocusEvent.SetCustomMinutes(45))
            val updated = awaitItem()
            assertEquals(FocusDuration.Custom, updated.duration)
            assertEquals(45, updated.customMinutes)
            assertEquals(45 * 60, updated.remainingSeconds)
            assertEquals(45 * 60, updated.totalSeconds)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
