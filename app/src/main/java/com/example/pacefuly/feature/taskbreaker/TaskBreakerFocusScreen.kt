package com.example.pacefuly.feature.taskbreaker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.CheckIcon
import com.example.pacefuly.core.designsystem.Coral
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SecondaryButton
import com.example.pacefuly.core.designsystem.SurfaceElevated
import com.example.pacefuly.feature.taskbreaker.data.StepDto

private val EXTRA_TIME_OPTIONS = listOf(2, 5, 10)

/**
 * Layar kerja setelah tugas dipecah: timer per langkah, pecah langkah jadi
 * sub-langkah, dan checklist progres. Semua state ada di ViewModel supaya
 * timer tetap jalan dan tidak reset saat layar dibangun ulang.
 */
@Composable
fun TaskBreakerFocusScreen(
    result: BreakdownResult.Success,
    focus: FocusUiState,
    onBack: () -> Unit,
    onToggleStepDone: (Int) -> Unit,
    onToggleSubDone: (Int, Int) -> Unit,
    onBreakCurrentStep: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenAddTime: () -> Unit,
    onAddTime: (Int) -> Unit,
    onDismissDialog: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
    showPaywall: Boolean = false,
    onOpenPremium: () -> Unit = {},
) {
    BackHandler(onBack = onBack)

    if (focus.isComplete) {
        CompleteContent(
            total = result.steps.size,
            encouragement = result.encouragement,
            onRestart = onRestart,
            modifier = modifier,
        )
        return
    }

    val steps = result.steps
    val currentStep = steps.getOrNull(focus.currentIndex)
    val completedCount = focus.done.size
    val total = steps.size
    val progress = if (total > 0) completedCount.toFloat() / total else 0f
    val isTimeUp = focus.remainingSeconds <= 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(24.dp))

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
                text = stringResource(R.string.tb_focus_title),
                style = MaterialTheme.typography.titleMedium,
                color = Muted,
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.size(44.dp))
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = result.title.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = Muted,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(14.dp))

        TimerCard(
            remainingSeconds = focus.remainingSeconds,
            isRunning = focus.isRunning,
            isTimeUp = isTimeUp,
            progress = progress,
            stepLabel = stringResource(R.string.tb_step_of, focus.currentIndex + 1, total),
            stepTitle = currentStep?.title.orEmpty(),
            onToggleTimer = onToggleTimer,
            onOpenAddTime = onOpenAddTime,
        )

        Spacer(Modifier.height(16.dp))

        BreakPanel(
            step = currentStep,
            stepNumber = focus.currentIndex + 1,
            onBreak = onBreakCurrentStep,
            onToggleSub = { subIndex -> onToggleSubDone(focus.currentIndex, subIndex) },
            showPaywall = showPaywall,
            onOpenPremium = onOpenPremium,
        )

        Spacer(Modifier.height(22.dp))

        ChecklistHeader(completedCount = completedCount, total = total)

        Spacer(Modifier.height(4.dp))

        steps.forEachIndexed { index, step ->
            ChecklistItem(
                index = index,
                step = step,
                isDone = index in focus.done,
                isActive = index == focus.currentIndex && index !in focus.done,
                onToggle = { onToggleStepDone(index) },
            )
        }

        Spacer(Modifier.height(28.dp))
    }

    focus.dialog?.let { dialog ->
        TimerDialog(
            dialog = dialog,
            onAddTime = onAddTime,
            onDismiss = onDismissDialog,
        )
    }
}

@Composable
private fun TimerCard(
    remainingSeconds: Int,
    isRunning: Boolean,
    isTimeUp: Boolean,
    progress: Float,
    stepLabel: String,
    stepTitle: String,
    onToggleTimer: () -> Unit,
    onOpenAddTime: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(FieldBackground)
            .padding(horizontal = 18.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(132.dp),
            contentAlignment = Alignment.Center,
        ) {
            val timerTrackColor = Lavender.copy(alpha = 0.18f)
            val timerArcColor = if (isTimeUp) Coral else Lavender
            Canvas(Modifier.size(132.dp)) {
                val strokeWidth = 10.dp.toPx()
                val inset = strokeWidth / 2
                val arcSize = androidx.compose.ui.geometry.Size(
                    size.width - strokeWidth,
                    size.height - strokeWidth,
                )
                drawArc(
                    color = timerTrackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth),
                )
                if (progress > 0f) {
                    drawArc(
                        color = timerArcColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatTime(remainingSeconds),
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isTimeUp) Coral else Lavender,
                )
                Text(
                    text = stringResource(
                        when {
                            isTimeUp -> R.string.tb_timer_timeup
                            isRunning -> R.string.tb_timer_running
                            else -> R.string.tb_timer_paused
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                    letterSpacing = 0.6.sp,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = stepLabel,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Lavender,
            letterSpacing = 0.5.sp,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = stepTitle,
            style = MaterialTheme.typography.titleLarge,
            color = Ink,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CompactButton(
                text = stringResource(if (isRunning) R.string.tb_pause else R.string.tb_resume),
                onClick = onToggleTimer,
                enabled = !isTimeUp,
                filled = true,
                modifier = Modifier.weight(1f),
            )
            CompactButton(
                text = stringResource(R.string.tb_add_time),
                onClick = onOpenAddTime,
                filled = false,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CompactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                when {
                    filled && enabled -> Lavender
                    filled -> Lavender.copy(alpha = 0.45f)
                    else -> SurfaceElevated
                },
            )
            .then(
                if (filled) Modifier
                else Modifier.border(1.5.dp, LavenderSoft, RoundedCornerShape(20.dp)),
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (filled) Color.White else Lavender,
            maxLines = 1,
        )
    }
}

@Composable
private fun BreakPanel(
    step: MicroStep?,
    stepNumber: Int,
    onBreak: () -> Unit,
    onToggleSub: (Int) -> Unit,
    showPaywall: Boolean = false,
    onOpenPremium: () -> Unit = {},
) {
    val subs = step?.subSteps

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, LavenderSoft, RoundedCornerShape(22.dp))
            .background(FieldBackground)
            .padding(14.dp),
    ) {
        when {
            step == null -> Unit

            step.isLoadingSub -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.tb_splitting),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }

            step.subError != null && subs == null -> Column {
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
                        modifier = Modifier.clickable(onClick = onBreak),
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

            subs.isNullOrEmpty() -> SecondaryButton(
                text = stringResource(R.string.tb_break_step),
                onClick = onBreak,
            )

            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.tb_substeps_for, stepNumber),
                        style = MaterialTheme.typography.labelMedium,
                        color = Lavender,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(LavenderSoft)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "${step.subDone.size}/${subs.size}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                subs.forEachIndexed { subIndex, sub ->
                    val checked = subIndex in step.subDone
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        CheckBox(checked = checked, onClick = { onToggleSub(subIndex) })
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (checked) Muted else Ink,
                                textDecoration = if (checked) TextDecoration.LineThrough else null,
                            )
                            Text(
                                text = stringResource(R.string.tb_minutes, sub.duration),
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                    }
                }

                if (step.subDone.size < subs.size) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.tb_sub_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistHeader(completedCount: Int, total: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.tb_checklist),
            style = MaterialTheme.typography.titleLarge,
            color = Ink,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(LavenderSoft)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(
                text = "$completedCount/$total",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun ChecklistItem(
    index: Int,
    step: MicroStep,
    isDone: Boolean,
    isActive: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isActive) FieldBackground else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.Top,
    ) {
        CheckBox(checked = isDone, onClick = onToggle)
        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.tb_step_label, index + 1, step.title),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDone) Muted else Ink,
                textDecoration = if (isDone) TextDecoration.LineThrough else null,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.tb_minutes, step.durationMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )

            step.subSteps?.takeIf { it.isNotEmpty() }?.let { subs ->
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(FieldBackground)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    subs.forEach { sub ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(LavenderSoft),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${sub.title} · ${sub.duration} mnt",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                    }
                }
            }
        }

        if (isActive) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .clip(RoundedCornerShape(999.dp))
                    .background(LavenderSoft)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.tb_now).uppercase(),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun CheckBox(checked: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(top = 1.dp)
            .size(26.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (checked) Lavender else SurfaceElevated)
            .border(
                width = 2.dp,
                color = if (checked) Lavender else LavenderSoft,
                shape = RoundedCornerShape(9.dp),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) CheckIcon(tint = Color.White, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun TimerDialog(
    dialog: FocusDialog,
    onAddTime: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (dialog == FocusDialog.TimeUp) "⏰" else "⏳",
                fontSize = 40.sp,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(
                    if (dialog == FocusDialog.TimeUp) R.string.tb_timeup_title
                    else R.string.tb_add_time_title,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (dialog == FocusDialog.TimeUp) R.string.tb_timeup_text
                    else R.string.tb_add_time_text,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EXTRA_TIME_OPTIONS.forEach { minutes ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(FieldBackground)
                            .border(1.dp, LavenderSoft, RoundedCornerShape(999.dp))
                            .clickable { onAddTime(minutes) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.tb_add_minutes, minutes),
                            style = MaterialTheme.typography.labelMedium,
                            color = Lavender,
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = stringResource(
                    if (dialog == FocusDialog.TimeUp) R.string.tb_later else R.string.tb_cancel,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun CompleteContent(
    total: Int,
    encouragement: String,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.size(44.dp))
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.tb_created_title),
                style = MaterialTheme.typography.titleMedium,
                color = Muted,
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.size(44.dp))
        }

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(CardPeach)
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.il_cat_sit),
                contentDescription = null,
                modifier = Modifier.size(150.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.tb_complete_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = encouragement,
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(CardBlue)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.tb_complete_stats, total),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Lavender,
                )
            }
        }

        Spacer(Modifier.weight(1f))

        PrimaryButton(
            text = stringResource(R.string.tb_break_another),
            onClick = onRestart,
        )

        Spacer(Modifier.height(28.dp))
    }
}

private fun formatTime(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}
