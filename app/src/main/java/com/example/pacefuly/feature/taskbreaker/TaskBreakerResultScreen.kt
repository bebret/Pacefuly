package com.example.pacefuly.feature.taskbreaker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SecondaryButton
import com.example.pacefuly.feature.taskbreaker.data.StepDto

@Composable
fun TaskBreakerResultScreen(
    result: BreakdownResult,
    onBack: () -> Unit,
    onToggleStep: (Int) -> Unit,
    onRetrySubSteps: (Int) -> Unit,
    onStartWork: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
    showPaywall: Boolean = false,
    onOpenPremium: () -> Unit = {},
) {
    when (result) {
        is BreakdownResult.Refused -> RefusalContent(
            reason = result.reason,
            onBack = onBack,
            modifier = modifier,
        )

        is BreakdownResult.Success -> StepsContent(
            result = result,
            onBack = onBack,
            onToggleStep = onToggleStep,
            onRetrySubSteps = onRetrySubSteps,
            onStartWork = onStartWork,
            onRestart = onRestart,
            modifier = modifier,
            showPaywall = showPaywall,
            onOpenPremium = onOpenPremium,
        )
    }
}

@Composable
private fun RefusalContent(
    reason: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        BackRow(title = stringResource(R.string.tb_refused_title), onBack = onBack)
        Spacer(Modifier.weight(1f))
        Text(
            text = "🤔",
            fontSize = 48.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = reason,
            style = MaterialTheme.typography.bodyLarge,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(28.dp))
        PrimaryButton(
            text = stringResource(R.string.tb_try_again),
            onClick = onBack,
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun StepsContent(
    result: BreakdownResult.Success,
    onBack: () -> Unit,
    onToggleStep: (Int) -> Unit,
    onRetrySubSteps: (Int) -> Unit,
    onStartWork: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
    showPaywall: Boolean = false,
    onOpenPremium: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        BackRow(title = stringResource(R.string.tb_result_title), onBack = onBack)

        Spacer(Modifier.height(18.dp))

        Text(
            text = stringResource(R.string.tb_steps_for),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = result.title,
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
        )

        Spacer(Modifier.height(20.dp))

        result.steps.forEachIndexed { index, step ->
            StepCard(
                index = index,
                step = step,
                onToggle = { onToggleStep(index) },
                onRetry = { onRetrySubSteps(index) },
                showPaywall = showPaywall,
                onOpenPremium = onOpenPremium,
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CardPeach)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.il_cat_sit),
                contentDescription = null,
                modifier = Modifier.size(76.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = stringResource(R.string.tb_great_job),
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = result.encouragement,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = stringResource(R.string.tb_start_work),
            onClick = onStartWork,
        )

        Spacer(Modifier.height(12.dp))

        SecondaryButton(
            text = stringResource(R.string.tb_break_another),
            onClick = onRestart,
            modifier = Modifier.height(56.dp),
        )

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun StepCard(
    index: Int,
    step: MicroStep,
    onToggle: () -> Unit,
    onRetry: () -> Unit,
    showPaywall: Boolean = false,
    onOpenPremium: () -> Unit = {},
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (step.isExpanded) 90f else 0f,
        animationSpec = tween(220),
        label = "chevron",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBlue),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(LavenderSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.tb_minutes, step.durationMinutes),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }

            Spacer(Modifier.width(8.dp))

            if (step.isLoadingSub) {
                Text(
                    text = "...",
                    style = MaterialTheme.typography.labelMedium,
                    color = LavenderSoft,
                )
            } else {
                Text(
                    text = "›",
                    fontSize = 24.sp,
                    color = LavenderSoft,
                    modifier = Modifier.rotate(chevronRotation),
                )
            }
        }

        AnimatedVisibility(
            visible = step.isExpanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(120)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(LavenderSoft.copy(alpha = 0.25f)),
                )
                Spacer(Modifier.height(12.dp))

                when {
                    step.subError != null -> {
                        Text(
                            text = step.subError,
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.tb_retry),
                                style = MaterialTheme.typography.labelMedium,
                                color = Lavender,
                                modifier = Modifier.clickable(onClick = onRetry),
                            )
                            if (showPaywall) {
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = stringResource(R.string.premium_open),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Lavender,
                                    modifier = Modifier.clickable(onClick = onOpenPremium),
                                )
                            }
                        }
                    }

                    step.subSteps == null -> {
                        Text(
                            text = stringResource(R.string.tb_splitting),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }

                    else -> SubStepList(steps = step.subSteps)
                }
            }
        }
    }
}

@Composable
private fun SubStepList(steps: List<StepDto>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        steps.forEach { sub ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(LavenderSoft),
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = sub.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink,
                    )
                    Text(
                        text = stringResource(R.string.tb_minutes, sub.duration),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun BackRow(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.CenterStart,
        ) {
            BackArrowIcon(tint = Ink)
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Muted,
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.size(44.dp))
    }
}
