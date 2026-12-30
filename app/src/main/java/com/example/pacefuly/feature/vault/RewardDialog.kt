package com.example.pacefuly.feature.vault

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SurfaceElevated
import com.example.pacefuly.feature.vault.data.RewardResult
import com.example.pacefuly.feature.vault.data.RewardSource
import com.example.pacefuly.feature.vault.data.VaultRules

/** Umpan balik positif setelah langkah, tugas, sesi fokus, atau saat kembali. */
@Composable
fun RewardDialog(
    result: RewardResult,
    onDismiss: () -> Unit,
) {
    val titleRes = when (result.source) {
        RewardSource.StepDone -> R.string.reward_step_title
        RewardSource.TaskComplete -> R.string.reward_task_title
        RewardSource.FocusSession -> R.string.reward_focus_title
        RewardSource.WelcomeBack -> R.string.reward_welcome_title
    }
    val bodyRes = when (result.source) {
        RewardSource.StepDone -> R.string.reward_step_body
        RewardSource.TaskComplete -> R.string.reward_task_body
        RewardSource.FocusSession -> R.string.reward_focus_body
        RewardSource.WelcomeBack -> R.string.reward_welcome_body
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val item = result.item
            if (item != null) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(CardPeach),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = item.emoji, fontSize = 44.sp)
                }
            } else {
                Image(
                    painter = painterResource(R.drawable.il_cat_sit),
                    contentDescription = null,
                    modifier = Modifier.size(110.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(CardBlue)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.reward_xp_gained, result.xpGained),
                    style = MaterialTheme.typography.labelMedium,
                    color = Lavender,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (item != null) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardPeach)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SurfaceElevated.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = item.emoji, fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                        )
                        Text(
                            text = stringResource(
                                R.string.reward_item_meta,
                                item.rarity.label,
                                item.kind.label,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (result.isDuplicate) {
                        stringResource(R.string.reward_duplicate_item, result.duplicateBonusXp)
                    } else {
                        stringResource(R.string.reward_new_item)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (result.isDuplicate) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (result.isDuplicate) Muted else Lavender,
                    textAlign = TextAlign.Center,
                )
            }

            val leveledUpTo = result.leveledUpTo
            if (leveledUpTo != null) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(FieldBackground)
                        .border(1.dp, LavenderSoft, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "🎉", fontSize = 18.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            R.string.reward_level_up,
                            leveledUpTo,
                            VaultRules.titleForLevel(leveledUpTo),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = Lavender,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            PrimaryButton(
                text = stringResource(R.string.reward_dismiss),
                onClick = onDismiss,
            )
        }
    }
}
