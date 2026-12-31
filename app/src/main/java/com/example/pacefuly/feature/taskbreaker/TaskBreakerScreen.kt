package com.example.pacefuly.feature.taskbreaker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.core.designsystem.SurfaceBackground
import com.example.pacefuly.feature.vault.RewardDialog

private enum class TaskBreakerStage { Input, Result, Focus }

@Composable
fun TaskBreakerScreen(
    onExit: () -> Unit,
    resume: Boolean = false,
    onOpenPremium: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: TaskBreakerViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val result = state.result

    LaunchedEffect(resume) {
        if (resume) viewModel.restoreSavedPlan()
    }

    val stage = when {
        result == null -> TaskBreakerStage.Input
        state.showFocus && result is BreakdownResult.Success -> TaskBreakerStage.Focus
        else -> TaskBreakerStage.Result
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBackground),
    ) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                if (forward) {
                    (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 4 } +
                        fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { -it / 8 } +
                            fadeOut(tween(200)))
                } else {
                    (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { -it / 8 } +
                        fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 4 } +
                            fadeOut(tween(200)))
                }
            },
            label = "taskbreaker",
        ) { current ->
            when (current) {
                TaskBreakerStage.Input -> TaskBreakerInputScreen(
                    onBack = onExit,
                    onOpenPremium = onOpenPremium,
                    viewModel = viewModel,
                )

                TaskBreakerStage.Result -> if (result != null) {
                    TaskBreakerResultScreen(
                        result = result,
                        onBack = { viewModel.onEvent(TaskBreakerEvent.Reset) },
                        onToggleStep = { viewModel.onEvent(TaskBreakerEvent.ToggleStep(it)) },
                        onRetrySubSteps = { viewModel.onEvent(TaskBreakerEvent.RetrySubSteps(it)) },
                        onStartWork = { viewModel.onEvent(TaskBreakerEvent.StartFocus) },
                        onRestart = {
                            viewModel.onEvent(TaskBreakerEvent.Reset)
                            onExit()
                        },
                        showPaywall = state.paywall,
                        onOpenPremium = onOpenPremium,
                    )
                }

                TaskBreakerStage.Focus -> {
                    val success = result as BreakdownResult.Success
                    TaskBreakerFocusScreen(
                        result = success,
                        focus = state.focus,
                        onBack = { viewModel.onEvent(TaskBreakerEvent.BackToResult) },
                        onToggleStepDone = { viewModel.onEvent(TaskBreakerEvent.ToggleStepDone(it)) },
                        onToggleSubDone = { index, sub ->
                            viewModel.onEvent(TaskBreakerEvent.ToggleSubDone(index, sub))
                        },
                        onBreakCurrentStep = { viewModel.onEvent(TaskBreakerEvent.BreakCurrentStep) },
                        onToggleTimer = { viewModel.onEvent(TaskBreakerEvent.ToggleTimer) },
                        onOpenAddTime = { viewModel.onEvent(TaskBreakerEvent.OpenAddTime) },
                        onAddTime = { viewModel.onEvent(TaskBreakerEvent.AddTime(it)) },
                        onDismissDialog = { viewModel.onEvent(TaskBreakerEvent.DismissDialog) },
                        onRestart = {
                            viewModel.onEvent(TaskBreakerEvent.Reset)
                            onExit()
                        },
                        showPaywall = state.paywall,
                        onOpenPremium = onOpenPremium,
                    )
                }
            }
        }

        state.reward?.let { reward ->
            RewardDialog(
                result = reward,
                onDismiss = { viewModel.onEvent(TaskBreakerEvent.DismissReward) },
            )
        }
    }
}
