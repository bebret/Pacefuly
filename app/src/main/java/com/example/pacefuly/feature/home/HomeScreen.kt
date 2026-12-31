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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.pacefuly.core.designsystem.PurpleBackground
import com.example.pacefuly.core.designsystem.StarIcon
import com.example.pacefuly.core.designsystem.Track
import com.example.pacefuly.feature.companion.AvatarPreset
import com.example.pacefuly.feature.companion.CompanionAvatar
import com.example.pacefuly.feature.companion.CompanionAvatars
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatarStore
import com.example.pacefuly.feature.premium.data.PremiumRules
import com.example.pacefuly.feature.premium.data.PremiumStore
import com.example.pacefuly.feature.premium.data.PremiumTier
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
    onOpenPremium: () -> Unit = {},
) {
    val snapshot by VaultStore.state.collectAsStateWithLifecycle()
    val activePlan by TaskPlanStore.active.collectAsStateWithLifecycle()
    val level = remember(snapshot.xp) { VaultRules.levelInfo(snapshot.xp) }
    val companionAvatarId by CompanionStore.avatarId.collectAsStateWithLifecycle()
    val customAvatars by CustomAvatarStore.avatars.collectAsStateWithLifecycle()
    val companionAvatar = remember(companionAvatarId, customAvatars) {
        CompanionAvatars.find(companionAvatarId, customAvatars, CustomAvatarStore::filePath)
    }
    val premiumSnapshot by PremiumStore.state.collectAsStateWithLifecycle()
    val premiumTier = remember(premiumSnapshot) { PremiumRules.tier(premiumSnapshot) }
    val trialDaysLeft = remember(premiumSnapshot) {
        PremiumRules.trialDaysLeft(premiumSnapshot)
    }
    val openVaultLabel = stringResource(R.string.cd_open_vault)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(R.drawable.bg_watercolor),
                    contentDescription = null,
                    alpha = if (IsDarkTheme) 0.12f else 1f,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(620.dp)
                        .align(Alignment.TopCenter),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .offset(y = 440.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, PurpleBackground),
                            ),
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 29.dp),
                ) {
                    Spacer(Modifier.height(126.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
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
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenVault)
                                .semantics { contentDescription = openVaultLabel },
                            contentAlignment = Alignment.Center,
                        ) {
                            StarIcon(
                                tint = AccentOrange,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(28.dp))

                    ActiveTaskCard(
                        plan = activePlan,
                        onResume = onResumeTask,
                        onStartNew = onStartTask,
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.home_menu_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = Muted,
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TaskBreakerTile(
                            onClick = onStartTask,
                            modifier = Modifier.weight(1f),
                        )
                        CompanionTile(
                            avatar = companionAvatar,
                            onClick = onOpenCompanion,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        VaultTile(
                            level = level,
                            onClick = onOpenVault,
                            modifier = Modifier.weight(1f),
                        )
                        PremiumTile(
                            tier = premiumTier,
                            trialDaysLeft = trialDaysLeft,
                            onClick = onOpenPremium,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    AffirmationCard()

                    Spacer(Modifier.height(36.dp))
                }
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(CardBlue)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CardPeach),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TaskBreakerTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MenuTile(
        title = stringResource(R.string.tb_home_card_title),
        subtitle = stringResource(R.string.tb_home_card_subtitle),
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(text = "🪄", fontSize = 20.sp)
    }
}

@Composable
private fun CompanionTile(
    avatar: AvatarPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MenuTile(
        title = stringResource(R.string.companion_home_menu_title),
        subtitle = stringResource(R.string.companion_home_menu_subtitle, avatar.name),
        onClick = onClick,
        modifier = modifier,
    ) {
        CompanionAvatar(preset = avatar, size = 34.dp, showRing = false)
    }
}

@Composable
private fun VaultTile(
    level: LevelInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MenuTile(
        title = stringResource(R.string.vault_home_card_title),
        subtitle = stringResource(
            R.string.vault_home_card_subtitle,
            level.level,
            level.totalXp,
        ),
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(text = "🎁", fontSize = 20.sp)
    }
}

@Composable
private fun PremiumTile(
    tier: PremiumTier,
    trialDaysLeft: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MenuTile(
        title = stringResource(R.string.premium_home_card_title),
        subtitle = when (tier) {
            PremiumTier.Free -> stringResource(R.string.premium_home_free)
            PremiumTier.Trial -> stringResource(R.string.premium_home_trial, trialDaysLeft)
            PremiumTier.Premium -> stringResource(R.string.premium_home_premium)
        },
        onClick = onClick,
        modifier = modifier,
    ) {
        StarIcon(tint = AccentOrange, modifier = Modifier.size(22.dp))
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardPeach)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_affirmation),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.home_quote),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 13.sp,
                color = Muted,
            )
        }
        Spacer(Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CardBlue),
            contentAlignment = Alignment.Center,
        ) {
            HeartIcon(tint = LavenderSoft, modifier = Modifier.size(34.dp))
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
