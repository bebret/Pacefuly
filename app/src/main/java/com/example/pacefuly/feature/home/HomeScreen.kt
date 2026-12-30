package com.example.pacefuly.feature.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.AccentOrange
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.HeartIcon
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.IsDarkTheme
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PacefulyTheme
import com.example.pacefuly.core.designsystem.StarIcon
import com.example.pacefuly.core.designsystem.Track
import com.example.pacefuly.feature.companion.AvatarPreset
import com.example.pacefuly.feature.companion.CompanionAvatar
import com.example.pacefuly.feature.companion.CompanionAvatars
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatarStore
import com.example.pacefuly.feature.taskbreaker.data.SavedTaskPlan
import com.example.pacefuly.feature.taskbreaker.data.TaskPlanStore
import com.example.pacefuly.feature.vault.data.LevelInfo
import com.example.pacefuly.feature.vault.data.VaultRules
import com.example.pacefuly.feature.vault.data.VaultStore

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onStartTask: () -> Unit = {},
    onResumeTask: () -> Unit = {},
    onOpenVault: () -> Unit = {},
    onOpenCompanion: () -> Unit = {},
) {
    val snapshot by VaultStore.state.collectAsStateWithLifecycle()
    val activePlan by TaskPlanStore.active.collectAsStateWithLifecycle()
    val level = remember(snapshot.xp) { VaultRules.levelInfo(snapshot.xp) }
    val companionAvatarId by CompanionStore.avatarId.collectAsStateWithLifecycle()
    val customAvatars by CustomAvatarStore.avatars.collectAsStateWithLifecycle()
    val companionAvatar = remember(companionAvatarId, customAvatars) {
        CompanionAvatars.find(companionAvatarId, customAvatars, CustomAvatarStore::filePath)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_watercolor),
            contentDescription = null,
            alpha = if (IsDarkTheme) 0.14f else 1f,
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
                .align(Alignment.TopCenter),
        )

        StarIcon(
            tint = AccentOrange,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 42.dp, end = 26.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 29.dp),
        ) {
            Spacer(Modifier.height(126.dp))

            Text(
                text = stringResource(R.string.home_greeting),
                style = MaterialTheme.typography.headlineLarge,
                color = Ink,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.home_prompt),
                style = MaterialTheme.typography.bodyLarge,
                color = Ink,
            )

            Spacer(Modifier.height(30.dp))

            ActiveTaskCard(
                plan = activePlan,
                onResume = onResumeTask,
                onStartNew = onStartTask,
            )

            Spacer(Modifier.height(18.dp))

            TaskBreakerCard(onClick = onStartTask)

            Spacer(Modifier.height(18.dp))

            CompanionCard(avatar = companionAvatar, onClick = onOpenCompanion)

            Spacer(Modifier.height(18.dp))

            AffirmationCard()

            Spacer(Modifier.height(18.dp))

            VaultCard(level = level, onClick = onOpenVault)

            Spacer(Modifier.height(36.dp))
        }
    }
}

@Composable
private fun TaskBreakerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardPeach)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardBlue),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "🪄", fontSize = 22.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.tb_home_card_title),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.tb_home_card_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        Text(
            text = stringResource(R.string.tb_home_card_action),
            style = MaterialTheme.typography.labelMedium,
            color = Lavender,
        )
    }
}

@Composable
private fun CompanionCard(
    avatar: AvatarPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardBlue)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompanionAvatar(preset = avatar, size = 48.dp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.companion_title_with_name, avatar.name),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.companion_home_card_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        Text(
            text = stringResource(R.string.companion_home_card_action),
            style = MaterialTheme.typography.labelMedium,
            color = Lavender,
        )
    }
}

@Composable
private fun VaultCard(
    level: LevelInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardBlue)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardPeach),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "🎁", fontSize = 22.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.vault_home_card_title),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(
                    R.string.vault_home_card_subtitle,
                    level.level,
                    level.totalXp,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        Text(
            text = stringResource(R.string.vault_home_card_action),
            style = MaterialTheme.typography.labelMedium,
            color = Lavender,
        )
    }
}

@Composable
private fun ActiveTaskCard(
    plan: SavedTaskPlan?,
    onResume: () -> Unit,
    onStartNew: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = plan?.takeIf { it.steps.isNotEmpty() }
    val progress = active?.percent ?: 0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardBlue)
            .padding(24.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_active_task),
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                )
                if (active != null) {
                    Text(
                        text = "$progress%",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(27.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Track),
            ) {
                if (progress > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress / 100f)
                            .height(27.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(LavenderSoft),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            if (active != null) {
                Text(
                    text = active.title.ifBlank { active.task }.ifBlank { "Rencana Tugas" },
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    modifier = Modifier.padding(end = 130.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        R.string.home_task_estimate_minutes,
                        active.remainingMinutes,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(16.dp))
                ActionPill(
                    text = stringResource(R.string.action_continue),
                    onClick = onResume,
                )
            } else {
                Text(
                    text = stringResource(R.string.home_task_empty_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    modifier = Modifier.padding(end = 130.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.home_task_empty_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(end = 96.dp),
                )
                Spacer(Modifier.height(16.dp))
                ActionPill(
                    text = stringResource(R.string.home_task_new),
                    onClick = onStartNew,
                )
            }
        }

        Image(
            painter = painterResource(R.drawable.il_cat_sit),
            contentDescription = null,
            modifier = Modifier
                .size(140.dp)
                .align(Alignment.BottomEnd),
        )
    }
}

@Composable
private fun ActionPill(
    text: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(21.dp))
            .background(Lavender)
            .clickable(onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 11.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
        )
    }
}

@Composable
private fun AffirmationCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardPeach)
            .padding(24.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.il_tree),
            contentDescription = null,
            modifier = Modifier
                .size(132.dp)
                .align(Alignment.BottomEnd),
        )

        Column(modifier = Modifier.fillMaxWidth(0.6f)) {
            Text(
                text = stringResource(R.string.home_affirmation),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            HeartIcon(tint = LavenderSoft, modifier = Modifier.size(20.dp))

            Spacer(Modifier.height(30.dp))

            Text(
                text = stringResource(R.string.home_quote),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 13.sp,
                color = Muted,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HomeScreenPreview() {
    PacefulyTheme {
        Box(Modifier.fillMaxSize()) {
            HomeScreen()
        }
    }
}
