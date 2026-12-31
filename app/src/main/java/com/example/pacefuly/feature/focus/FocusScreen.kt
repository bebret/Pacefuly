package com.example.pacefuly.feature.focus

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.CompanionText
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.IsDarkTheme
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PacefulyTheme
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SecondaryButton
import com.example.pacefuly.core.designsystem.SurfaceElevated
import com.example.pacefuly.feature.companion.CompanionAvatar
import com.example.pacefuly.feature.companion.CompanionAvatars
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatarStore
import com.example.pacefuly.feature.vault.RewardDialog
import kotlin.math.ln

private val CalmMint = Color(0xFFBFE8DC)
private val CalmSky = Color(0xFFD8E4FF)
private val CalmCream = Color(0xFFFFF3E4)
private val CalmRose = Color(0xFFFFE0E0)

private val DarkCalmMint = Color(0xFF1D3330)
private val DarkCalmSky = Color(0xFF1E2640)
private val DarkCalmCream = Color(0xFF332828)
private val DarkCalmRose = Color(0xFF38222C)

@Composable
fun FocusScreen(
    modifier: Modifier = Modifier,
    viewModel: FocusViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                FocusEffect.SessionComplete -> {
                    if (viewModel.uiState.value.hapticOnEnd) {
                        haptics.performHapticFeedback(
                            androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress,
                        )
                    }
                }
            }
        }
    }

    val context = LocalContext.current
    var pendingNotificationEvent by remember { mutableStateOf<FocusEvent?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        pendingNotificationEvent?.let(viewModel::onEvent)
        pendingNotificationEvent = null
    }

    val onEvent: (FocusEvent) -> Unit = { event ->
        val asksNotification = event == FocusEvent.Start || event == FocusEvent.Resume
        val needsPermission = asksNotification &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED

        if (needsPermission) {
            pendingNotificationEvent = event
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.onEvent(event)
        }
    }

    val pendingMinutes by FocusShortcut.pendingMinutes.collectAsStateWithLifecycle()
    LaunchedEffect(pendingMinutes) {
        val minutes = pendingMinutes ?: return@LaunchedEffect
        onEvent(FocusEvent.SkipToSetup)
        onEvent(FocusEvent.SetCustomMinutes(minutes))
        FocusShortcut.consume()
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.phase,
            transitionSpec = {
                fadeIn(tween(420, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(260, easing = FastOutSlowInEasing))
            },
            label = "focus-phase",
        ) { phase ->
            when (phase) {
                FocusPhase.Setup -> FocusSetupContent(
                    state = state,
                    onEvent = onEvent,
                    modifier = modifier,
                )

                FocusPhase.Running, FocusPhase.Paused -> FocusRunningContent(
                    state = state,
                    onEvent = onEvent,
                    modifier = modifier,
                )

                FocusPhase.Complete -> FocusCompleteContent(
                    state = state,
                    onEvent = onEvent,
                    modifier = modifier,
                )
            }
        }

        state.reward?.let { reward ->
            RewardDialog(
                result = reward,
                onDismiss = { onEvent(FocusEvent.DismissReward) },
            )
        }
    }
}

/* ------------------------------ Setup ------------------------------ */

@Composable
private fun FocusSetupContent(
    state: FocusUiState,
    onEvent: (FocusEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        CalmBackdrop(phase = FocusPhase.Setup, soft = state.softAnimations)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SurfaceElevated.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = stringResource(R.string.focus_eyebrow).uppercase(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Lavender,
                        letterSpacing = 1.4.sp,
                    )
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated.copy(alpha = 0.7f))
                        .clickable(onClick = { onEvent(FocusEvent.ToggleSoftAnimations) }),
                    contentAlignment = Alignment.Center,
                ) {
                    LeafGlyph(tint = if (state.softAnimations) Lavender else Muted)
                }
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = stringResource(R.string.focus_setup_title),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 36.sp,
                lineHeight = 44.sp,
                color = Ink,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.focus_setup_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Muted,
            )

            Spacer(Modifier.height(26.dp))

            PreviewRing(
                minutes = state.selectedMinutes,
                soft = state.softAnimations,
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.focus_duration_label),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FocusDuration.entries.forEach { duration ->
                    DurationOption(
                        duration = duration,
                        minutes = if (duration == FocusDuration.Custom) {
                            state.customMinutes
                        } else {
                            duration.minutes
                        },
                        selected = state.duration == duration,
                        onClick = { onEvent(FocusEvent.SelectDuration(duration)) },
                    )
                }

                AnimatedVisibility(
                    visible = state.duration == FocusDuration.Custom,
                    enter = expandVertically(tween(260, easing = FastOutSlowInEasing)) +
                        fadeIn(tween(260)),
                    exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) +
                        fadeOut(tween(140)),
                ) {
                    CustomDurationPicker(
                        minutes = state.customMinutes,
                        onMinutesChange = { onEvent(FocusEvent.SetCustomMinutes(it)) },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                SpeakerGlyph(tint = Ink)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.focus_ambient_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                )
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AmbientSound.entries.forEach { sound ->
                    AmbientChip(
                        sound = sound,
                        selected = state.ambient == sound,
                        onClick = { onEvent(FocusEvent.SelectAmbient(sound)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            SoftSettingRow(
                title = stringResource(R.string.focus_soft_animations),
                description = stringResource(R.string.focus_soft_animations_desc),
                checked = state.softAnimations,
                onCheckedChange = { onEvent(FocusEvent.ToggleSoftAnimations) },
            )
            Spacer(Modifier.height(10.dp))
            SoftSettingRow(
                title = stringResource(R.string.focus_haptic),
                description = stringResource(R.string.focus_haptic_desc),
                checked = state.hapticOnEnd,
                onCheckedChange = { onEvent(FocusEvent.ToggleHaptic) },
            )

            Spacer(Modifier.height(30.dp))

            PrimaryButton(
                text = stringResource(R.string.focus_start),
                onClick = { onEvent(FocusEvent.Start) },
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.focus_ready_hint),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun DurationOption(
    duration: FocusDuration,
    minutes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val border = if (selected) Lavender else LavenderSoft.copy(alpha = 0.5f)
    val background = if (selected) Lavender.copy(alpha = 0.14f) else SurfaceElevated.copy(alpha = 0.72f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .border(1.5.dp, border, RoundedCornerShape(20.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) Lavender else Color.Transparent)
                .border(2.dp, if (selected) Lavender else LavenderSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = duration.label,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Text(
                text = duration.caption,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        Text(
            text = "$minutes",
            style = MaterialTheme.typography.headlineMedium,
            fontSize = 24.sp,
            color = if (selected) Lavender else Muted.copy(alpha = 0.6f),
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = "min",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun CustomDurationPicker(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
) {
    val min = FocusDuration.MinCustomMinutes
    val max = FocusDuration.MaxCustomMinutes
    val step = FocusDuration.CustomStep
    val progress = (minutes - min).toFloat() / (max - min)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Lavender.copy(alpha = 0.07f))
            .border(1.5.dp, LavenderSoft.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepperButton(
                label = "−",
                enabled = minutes > min,
                onClick = { onMinutesChange(minutes - step) },
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$minutes",
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 40.sp,
                        lineHeight = 44.sp,
                        color = Lavender,
                    )
                    Text(
                        text = " menit",
                        style = MaterialTheme.typography.titleMedium,
                        color = Muted,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.focus_custom_range, min, max),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            StepperButton(
                label = "+",
                enabled = minutes < max,
                onClick = { onMinutesChange(minutes + step) },
            )
        }

        Spacer(Modifier.height(14.dp))

        var lastEmitted by remember { mutableIntStateOf(minutes) }
        LaunchedEffect(minutes) { lastEmitted = minutes }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .pointerInput(min, max, step) {
                    fun emitAt(x: Float) {
                        if (size.width <= 0) return
                        val raw = min + ((x / size.width) * (max - min)).toInt()
                        val snapped = snapMinutes(raw, min, max, step)
                        if (snapped != lastEmitted) {
                            lastEmitted = snapped
                            onMinutesChange(snapped)
                        }
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        emitAt(down.position.x)
                        down.consume()
                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change != null && change.pressed) {
                                emitAt(change.position.x)
                                change.consume()
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(SurfaceElevated.copy(alpha = 0.9f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(listOf(CalmMint, CalmSky, Lavender)),
                    ),
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val thumbSpace = maxWidth - 26.dp
                Box(
                    modifier = Modifier
                        .offset(x = thumbSpace * progress.coerceIn(0f, 1f))
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated)
                        .border(2.5.dp, Lavender, CircleShape),
                )
            }
        }
    }
}

private fun snapMinutes(raw: Int, min: Int, max: Int, step: Int): Int {
    val clamped = raw.coerceIn(min, max)
    val snapped = ((clamped + step / 2) / step) * step
    return snapped.coerceIn(min, max)
}

@Composable
private fun StepperButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (enabled) Lavender else Muted.copy(alpha = 0.4f)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (enabled) SurfaceElevated else SurfaceElevated.copy(alpha = 0.5f))
            .border(1.5.dp, tint.copy(alpha = 0.6f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium,
            fontSize = 22.sp,
            color = tint,
        )
    }
}

@Composable
private fun AmbientChip(
    sound: AmbientSound,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = when {
        selected -> Lavender
        else -> SurfaceElevated.copy(alpha = 0.72f)
    }
    Column(
        modifier = modifier
            .heightIn(min = 74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .border(
                width = 1.5.dp,
                color = if (selected) Lavender else LavenderSoft.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp),
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AmbientBadge(sound = sound, selected = selected)
        Spacer(Modifier.height(7.dp))
        Text(
            text = sound.label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else Ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun AmbientBadge(sound: AmbientSound, selected: Boolean) {
    val tint = if (selected) Color.White else Lavender
    val bg = if (selected) Color.White.copy(alpha = 0.22f) else Lavender.copy(alpha = 0.10f)
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        when (sound) {
            AmbientSound.None -> MoonGlyph(tint = tint, modifier = Modifier.size(18.dp))
            else -> SpeakerGlyph(tint = tint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SoftSettingRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceElevated.copy(alpha = 0.72f))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Lavender,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = LavenderSoft.copy(alpha = 0.6f),
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

/* ------------------------------ Running ------------------------------ */

@Composable
private fun FocusRunningContent(
    state: FocusUiState,
    onEvent: (FocusEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRunning = state.phase == FocusPhase.Running

    Box(modifier = modifier.fillMaxSize()) {
        CalmBackdrop(phase = state.phase, soft = state.softAnimations)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = state.durationLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = Muted,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SurfaceElevated.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (isRunning) R.string.focus_phase_running
                            else R.string.focus_phase_paused,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Lavender,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            BreathingTimer(
                remainingSeconds = state.remainingSeconds,
                progress = state.progress,
                minutes = state.selectedMinutes,
                soft = state.softAnimations && isRunning,
                paused = !isRunning,
            )

            Spacer(Modifier.height(18.dp))

            Text(
                text = formatClock(state.remainingSeconds),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 72.sp,
                lineHeight = 78.sp,
                color = Ink,
            )
            Text(
                text = stringResource(R.string.focus_remaining_label),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                letterSpacing = 0.8.sp,
            )

            Spacer(Modifier.height(22.dp))

            AmbientStatusBar(
                ambient = state.ambient,
                loading = state.isAmbientLoading,
                playing = isRunning,
                onSelect = { onEvent(FocusEvent.SelectAmbient(it)) },
            )

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                EndSessionButton(
                    onClick = { onEvent(FocusEvent.Reset) },
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(
                        if (isRunning) R.string.focus_pause else R.string.focus_resume,
                    ),
                    onClick = {
                        onEvent(if (isRunning) FocusEvent.Pause else FocusEvent.Resume)
                    },
                    modifier = Modifier.weight(1.4f),
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.focus_ready_hint),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AmbientStatusBar(
    ambient: AmbientSound,
    loading: Boolean,
    playing: Boolean,
    onSelect: (AmbientSound) -> Unit,
) {
    val active = playing && ambient != AmbientSound.None
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceElevated.copy(alpha = 0.72f))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SpeakerGlyph(tint = Lavender, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = when {
                    loading -> stringResource(R.string.focus_ambient_loading)
                    active -> stringResource(R.string.focus_ambient_playing, ambient.label)
                    else -> stringResource(R.string.focus_ambient_label)
                },
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AmbientSound.entries.forEach { sound ->
                val selected = sound == ambient
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) Lavender else FieldBackground)
                        .clickable { onSelect(sound) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = sound.label,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) Color.White else Muted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun BreathingTimer(
    remainingSeconds: Int,
    progress: Float,
    minutes: Int,
    soft: Boolean,
    paused: Boolean,
) {
    val transition = rememberInfiniteTransition(label = "breathe")
    val breath by transition.animateFloat(
        initialValue = 0.965f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 5200,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath-scale",
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = if (soft) 900 else 250,
            easing = FastOutSlowInEasing,
        ),
        label = "ring-progress",
    )

    val fraction = durationFraction(minutes)
    val ringDiameter by animateDpAsState(
        targetValue = (206 + 56 * fraction).dp,
        animationSpec = tween(560, easing = FastOutSlowInEasing),
        label = "ring-size",
    )
    val ringStroke by animateDpAsState(
        targetValue = (9 + 11 * fraction).dp,
        animationSpec = tween(560, easing = FastOutSlowInEasing),
        label = "ring-stroke",
    )
    val glowScale = if (soft) breath else 1f

    Box(
        modifier = Modifier.size(268.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(268.dp)
                .scale(glowScale)
                .alpha(if (paused) 0.5f else 1f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Lavender.copy(alpha = 0.16f),
                            Lavender.copy(alpha = 0.04f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        val ringTrackColor = SurfaceElevated.copy(alpha = 0.85f)
        val palette = ringPalette(fraction)
        Canvas(Modifier.size(ringDiameter)) {
            val stroke = ringStroke.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = ringTrackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke),
            )
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(palette),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }

        Image(
            painter = painterResource(R.drawable.il_cat_sit),
            contentDescription = null,
            modifier = Modifier
                .size(140.dp)
                .scale(if (soft) breath else 1f),
        )
    }
}

/** Palet ring bergeser dari mint (sesi singkat) ke lavender pekat (sesi panjang). */
@Composable
private fun ringPalette(fraction: Float): List<Color> {
    val warm = listOf(CalmMint, CalmSky, LavenderSoft, Lavender)
    val deep = listOf(CalmSky, LavenderSoft, Lavender, Ink.copy(alpha = 0.85f))
    return warm.zip(deep) { a, b -> androidx.compose.ui.graphics.lerp(a, b, fraction) }
}

@Composable
private fun EndSessionButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(70.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceElevated.copy(alpha = 0.85f))
            .border(1.5.dp, LavenderSoft.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.focus_end),
            style = MaterialTheme.typography.titleMedium,
            color = Lavender,
        )
    }
}

/* ------------------------------ Complete ------------------------------ */

@Composable
private fun FocusCompleteContent(
    state: FocusUiState,
    onEvent: (FocusEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        CalmBackdrop(phase = FocusPhase.Complete, soft = state.softAnimations)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(SurfaceElevated.copy(alpha = 0.82f))
                    .padding(vertical = 30.dp, horizontal = 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape)
                            .background(CardPeach),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.il_cat_sit),
                            contentDescription = null,
                            modifier = Modifier.size(126.dp),
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = stringResource(R.string.focus_complete_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.focus_complete_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(CardBlue)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CalmMintDot()
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                R.string.focus_complete_stat,
                                state.cyclesCompleted,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Lavender,
                        )
                    }
                }
            }

            if (state.completedMinutes >= 25) {
                Spacer(Modifier.height(16.dp))
                CompanionCheckIn(minutes = state.completedMinutes)
            }

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.focus_again),
                onClick = { onEvent(FocusEvent.Reset) },
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.focus_back_home),
                onClick = { onEvent(FocusEvent.SkipToSetup) },
                modifier = Modifier.height(58.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CompanionCheckIn(
    minutes: Int,
    modifier: Modifier = Modifier,
) {
    val avatarId by CompanionStore.avatarId.collectAsStateWithLifecycle()
    val customAvatars by CustomAvatarStore.avatars.collectAsStateWithLifecycle()
    val avatar = remember(avatarId, customAvatars) {
        CompanionAvatars.find(avatarId, customAvatars, CustomAvatarStore::filePath)
    }
    val message = if (minutes >= 50) {
        stringResource(R.string.focus_companion_checkin_long, minutes)
    } else {
        stringResource(R.string.focus_companion_checkin_short, minutes)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        CompanionAvatar(preset = avatar, size = 34.dp)
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(LavenderSoft)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = CompanionText,
            )
        }
    }
}

@Composable
private fun CalmMintDot() {
    Box(
        Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(CalmMint),
    )
}

/* ------------------------------ Shared ------------------------------ */

@Composable
private fun CalmBackdrop(phase: FocusPhase, soft: Boolean) {
    val transition = rememberInfiniteTransition(label = "backdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (soft) 9000 else 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )

    val isDark = IsDarkTheme
    val base = if (isDark) {
        when (phase) {
            FocusPhase.Setup -> listOf(DarkCalmSky, Color(0xFF211B36), DarkCalmCream)
            FocusPhase.Running, FocusPhase.Paused -> listOf(Color(0xFF1A223B), Color(0xFF201A33), DarkCalmMint)
            FocusPhase.Complete -> listOf(DarkCalmCream, DarkCalmRose, Color(0xFF211B36))
        }
    } else {
        when (phase) {
            FocusPhase.Setup -> listOf(CalmSky, Color(0xFFF3EEFF), CalmCream)
            FocusPhase.Running, FocusPhase.Paused -> listOf(Color(0xFFEAF1FF), Color(0xFFF5EEFF), CalmMint)
            FocusPhase.Complete -> listOf(CalmCream, CalmRose, Color(0xFFF3EEFF))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(base)),
    ) {
        val blobColor = if (isDark) DarkCalmMint else CalmMint
        Box(
            modifier = Modifier
                .size(320.dp)
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 10.dp)
                .scale(0.9f + drift * 0.2f)
                .alpha(0.5f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(blobColor.copy(alpha = 0.55f), Color.Transparent),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.BottomStart)
                .padding(bottom = 30.dp, start = 0.dp)
                .scale(1.1f - drift * 0.15f)
                .alpha(0.45f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(LavenderSoft.copy(alpha = 0.4f), Color.Transparent),
                    ),
                ),
        )
    }
}

@Composable
private fun PreviewRing(minutes: Int, soft: Boolean) {
    val transition = rememberInfiniteTransition(label = "preview")
    val breath by transition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "preview-breath",
    )

    val fraction = durationFraction(minutes)
    val sweep by animateFloatAsState(
        targetValue = 0.15f + 0.85f * fraction,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "preview-sweep",
    )
    val ringStroke by animateDpAsState(
        targetValue = (5f + 8f * fraction).dp,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "preview-stroke",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(SurfaceElevated.copy(alpha = 0.6f))
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(20.dp))
        Box(modifier = Modifier.size(112.dp), contentAlignment = Alignment.Center) {
            val previewTrackColor = Lavender.copy(alpha = 0.14f)
            val previewPalette = listOf(CalmMint, CalmSky, LavenderSoft, Lavender)
            Canvas(Modifier.size(112.dp)) {
                val stroke = ringStroke.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = previewTrackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(stroke),
                )
                drawArc(
                    brush = Brush.sweepGradient(previewPalette),
                    startAngle = -90f,
                    sweepAngle = 360f * sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            Image(
                painter = painterResource(R.drawable.il_cat_sit),
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .scale(if (soft) breath else 1f),
            )
        }
        Spacer(Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Siap untuk $minutes menit",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.focus_phase_ready),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccentDot(CalmMint)
                AccentDot(CalmSky)
                AccentDot(CalmRose)
            }
        }
        Spacer(Modifier.width(16.dp))
    }
}

@Composable
private fun AccentDot(color: Color) {
    Box(
        Modifier
            .padding(end = 6.dp)
            .size(14.dp)
            .clip(CircleShape)
            .background(color),
    )
}

private fun formatClock(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}

/** Posisi 0..1 durasi pada skala logaritmik [5, 120] menit agar tiap pilihan terasa berbeda. */
private fun durationFraction(minutes: Int): Float {
    val min = FocusDuration.MinCustomMinutes.toDouble()
    val max = FocusDuration.MaxCustomMinutes.toDouble()
    val value = minutes.coerceIn(min.toInt(), max.toInt()).toDouble()
    return (ln(value / min) / ln(max / min)).toFloat().coerceIn(0f, 1f)
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun FocusSetupPreview() {
    PacefulyTheme {
        FocusSetupContent(state = FocusUiState(), onEvent = {})
    }
}
