package com.example.pacefuly.feature.premium

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.AccentOrange
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.StarIcon
import com.example.pacefuly.core.designsystem.SurfaceBackground
import com.example.pacefuly.feature.premium.data.BillingUiState
import com.example.pacefuly.feature.premium.data.PremiumTier

@Composable
fun PremiumScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PremiumViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            TopBar(onBack = onBack)
            Spacer(Modifier.height(18.dp))

            HeroCard(tier = state.tier, trialDaysLeft = state.trialDaysLeft)

            state.message?.let { message ->
                Spacer(Modifier.height(14.dp))
                MessageBanner(
                    message = message,
                    onDismiss = { viewModel.onEvent(PremiumEvent.DismissMessage) },
                )
            }

            if (state.tier != PremiumTier.Premium) {
                Spacer(Modifier.height(16.dp))
                TrialCard(
                    trialStarted = state.trialStarted,
                    trialEnded = state.trialEnded,
                    trialDaysLeft = state.trialDaysLeft,
                    onStartTrial = { viewModel.onEvent(PremiumEvent.StartTrial) },
                )
            }

            Spacer(Modifier.height(16.dp))
            ComparisonCard()

            Spacer(Modifier.height(16.dp))
            SubscriptionCard(
                tier = state.tier,
                billing = state.billing,
                onSubscribe = {
                    val activity = context.findActivity()
                    if (activity != null) {
                        viewModel.onEvent(PremiumEvent.Subscribe(activity))
                    }
                },
                onRestore = { viewModel.onEvent(PremiumEvent.RestorePurchases) },
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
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
            text = stringResource(R.string.premium_title),
            style = MaterialTheme.typography.titleMedium,
            color = Muted,
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.size(44.dp))
    }
}

@Composable
private fun HeroCard(tier: PremiumTier, trialDaysLeft: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(CardPeach)
            .padding(22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardBlue),
                contentAlignment = Alignment.Center,
            ) {
                StarIcon(tint = AccentOrange, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (tier == PremiumTier.Trial) {
                        stringResource(R.string.premium_hero_trial_title, trialDaysLeft)
                    } else {
                        stringResource(
                            when (tier) {
                                PremiumTier.Free -> R.string.premium_hero_free_title
                                else -> R.string.premium_hero_premium_title
                            },
                        )
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        when (tier) {
                            PremiumTier.Free -> R.string.premium_hero_free_sub
                            PremiumTier.Trial -> R.string.premium_hero_trial_sub
                            PremiumTier.Premium -> R.string.premium_hero_premium_sub
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Lavender)
                .padding(horizontal = 14.dp, vertical = 5.dp),
        ) {
            Text(
                text = stringResource(
                    when (tier) {
                        PremiumTier.Free -> R.string.premium_plan_free
                        PremiumTier.Trial -> R.string.premium_plan_trial
                        PremiumTier.Premium -> R.string.premium_plan_premium
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun MessageBanner(
    message: String,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBlue)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = Ink,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.premium_message_close),
            style = MaterialTheme.typography.labelMedium,
            color = Lavender,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun TrialCard(
    trialStarted: Boolean,
    trialEnded: Boolean,
    trialDaysLeft: Int,
    onStartTrial: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBlue)
            .padding(20.dp),
    ) {
        Text(
            text = stringResource(R.string.premium_trial_title),
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = when {
                trialEnded -> stringResource(R.string.premium_trial_ended)
                trialStarted -> stringResource(R.string.premium_trial_active, trialDaysLeft)
                else -> stringResource(R.string.premium_trial_body)
            },
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
        )

        if (!trialStarted) {
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = stringResource(R.string.premium_trial_start),
                onClick = onStartTrial,
                modifier = Modifier.height(56.dp),
            )
        }
    }
}

@Composable
private fun ComparisonCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(FieldBackground)
            .padding(20.dp),
    ) {
        Text(
            text = stringResource(R.string.premium_compare_title),
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
        )
        Spacer(Modifier.height(14.dp))

        CompareRow(
            emoji = "🪄",
            title = stringResource(R.string.premium_compare_taskbreaker),
            free = stringResource(R.string.premium_compare_taskbreaker_free),
            premium = stringResource(R.string.premium_compare_taskbreaker_premium),
        )
        CompareRow(
            emoji = "💬",
            title = stringResource(R.string.premium_compare_companion),
            free = stringResource(R.string.premium_compare_companion_free),
            premium = stringResource(R.string.premium_compare_companion_premium),
        )
        CompareRow(
            emoji = "✨",
            title = stringResource(R.string.premium_compare_avatar),
            free = stringResource(R.string.premium_compare_avatar_free),
            premium = stringResource(R.string.premium_compare_avatar_premium),
        )
        CompareRow(
            emoji = "💜",
            title = stringResource(R.string.premium_compare_empathy),
            free = stringResource(R.string.premium_compare_empathy_free),
            premium = stringResource(R.string.premium_compare_empathy_premium),
        )

        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.premium_compare_free_note),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
        )
    }
}

@Composable
private fun CompareRow(
    emoji: String,
    title: String,
    free: String,
    premium: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CardBlue),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.premium_compare_free_tag, free),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Text(
                text = stringResource(R.string.premium_compare_premium_tag, premium),
                style = MaterialTheme.typography.bodySmall,
                color = Lavender,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun SubscriptionCard(
    tier: PremiumTier,
    billing: BillingUiState,
    onSubscribe: () -> Unit,
    onRestore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBlue)
            .padding(20.dp),
    ) {
        Text(
            text = stringResource(R.string.premium_subscribe_title),
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
        )
        Spacer(Modifier.height(8.dp))

        if (tier == PremiumTier.Premium) {
            Text(
                text = stringResource(R.string.premium_subscribe_active),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.premium_restore),
                style = MaterialTheme.typography.labelMedium,
                color = Lavender,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onRestore)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
            return@Column
        }

        val priceLabel = when {
            billing.productReady && billing.price != null ->
                stringResource(R.string.premium_subscribe_price, billing.price.orEmpty())

            billing.connected && !billing.productReady ->
                stringResource(R.string.premium_subscribe_no_product)

            else -> billing.statusMessage
                ?: stringResource(R.string.premium_subscribe_connecting)
        }

        Text(
            text = priceLabel,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (billing.productReady) Ink else Muted,
        )

        if (billing.statusMessage != null && billing.productReady) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = billing.statusMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }

        Spacer(Modifier.height(14.dp))

        PrimaryButton(
            text = stringResource(
                if (billing.purchaseInProgress) R.string.premium_subscribe_processing
                else R.string.premium_subscribe_button,
            ),
            onClick = onSubscribe,
            enabled = billing.productReady && !billing.purchaseInProgress,
            modifier = Modifier.height(56.dp),
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.premium_subscribe_note),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.premium_restore),
            style = MaterialTheme.typography.labelMedium,
            color = Lavender,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onRestore)
                .padding(vertical = 10.dp),
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
