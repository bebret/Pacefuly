package com.example.pacefuly.feature.empathy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SurfaceBackground
import com.example.pacefuly.core.designsystem.SurfaceElevated
import com.example.pacefuly.feature.premium.data.PremiumRules
import com.example.pacefuly.feature.premium.data.PremiumStore

@Composable
fun EmpathyScreen(
    onStartBreak: () -> Unit,
    onBreakTask: () -> Unit,
    onOpenPremium: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val premiumSnapshot by PremiumStore.state.collectAsStateWithLifecycle()
    val tier = remember(premiumSnapshot) { PremiumRules.tier(premiumSnapshot) }
    if (!PremiumRules.canUseEmpathy(tier)) {
        LockedEmpathyContent(onOpenPremium = onOpenPremium, modifier = modifier)
        return
    }

    var showOptions by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(26.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(SurfaceElevated.copy(alpha = 0.7f))
                .padding(horizontal = 14.dp, vertical = 7.dp),
        ) {
            Text(
                text = stringResource(R.string.empathy_eyebrow).uppercase(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Lavender,
                letterSpacing = 1.4.sp,
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = stringResource(R.string.empathy_title),
            style = MaterialTheme.typography.headlineLarge,
            color = Ink,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empathy_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
        )

        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CardPeach)
                .padding(vertical = 26.dp, horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "💜", fontSize = 48.sp)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.empathy_card_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = stringResource(R.string.empathy_checkin_button),
            onClick = { showOptions = true },
            enabled = !showOptions,
        )

        AnimatedVisibility(visible = showOptions) {
            Column {
                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardBlue)
                        .padding(20.dp),
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.empathy_response_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.empathy_response_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                EmpathyOption(
                    emoji = "🌿",
                    title = stringResource(R.string.empathy_break_title),
                    subtitle = stringResource(R.string.empathy_break_subtitle),
                    onClick = onStartBreak,
                )

                Spacer(Modifier.height(12.dp))

                EmpathyOption(
                    emoji = "🪄",
                    title = stringResource(R.string.empathy_breakdown_title),
                    subtitle = stringResource(R.string.empathy_breakdown_subtitle),
                    onClick = onBreakTask,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.empathy_later),
                    style = MaterialTheme.typography.labelMedium,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showOptions = false }
                        .padding(vertical = 12.dp),
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.empathy_manual_note),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun LockedEmpathyContent(
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(26.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(SurfaceElevated.copy(alpha = 0.7f))
                .padding(horizontal = 14.dp, vertical = 7.dp),
        ) {
            Text(
                text = stringResource(R.string.empathy_eyebrow).uppercase(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Lavender,
                letterSpacing = 1.4.sp,
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = stringResource(R.string.empathy_locked_title),
            style = MaterialTheme.typography.headlineLarge,
            color = Ink,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empathy_locked_body),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
        )

        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CardPeach)
                .padding(vertical = 26.dp, horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "💜", fontSize = 48.sp)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.empathy_card_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = stringResource(R.string.empathy_locked_button),
            onClick = onOpenPremium,
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.empathy_manual_note),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun EmpathyOption(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(FieldBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardBlue),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = emoji, fontSize = 22.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        Text(
            text = "→",
            style = MaterialTheme.typography.titleLarge,
            color = Lavender,
        )
    }
}
