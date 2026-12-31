package com.example.pacefuly.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.CheckIcon
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.IsDarkTheme
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SurfaceBackground
import com.example.pacefuly.core.session.SessionStore

@Composable
fun OnboardingScreen(
    onStart: (sensoryFriendly: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sensoryFriendly by remember { mutableStateOf(SessionStore.sensoryFriendly()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBackground),
    ) {
        Image(
            painter = painterResource(R.drawable.bg_watercolor),
            contentDescription = null,
            alpha = if (IsDarkTheme) 0.14f else 1f,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 29.dp),
        ) {
            Spacer(Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(CardPeach),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.il_cat_sit),
                    contentDescription = stringResource(R.string.cd_cat),
                    modifier = Modifier.size(140.dp),
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = stringResource(R.string.onboarding_title),
                style = MaterialTheme.typography.headlineLarge,
                color = Ink,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )

            Spacer(Modifier.height(24.dp))

            OnboardingFeature(
                emoji = "🪄",
                title = stringResource(R.string.onboarding_feature_break_title),
                subtitle = stringResource(R.string.onboarding_feature_break_sub),
            )
            Spacer(Modifier.height(12.dp))
            OnboardingFeature(
                emoji = "🌿",
                title = stringResource(R.string.onboarding_feature_focus_title),
                subtitle = stringResource(R.string.onboarding_feature_focus_sub),
            )
            Spacer(Modifier.height(12.dp))
            OnboardingFeature(
                emoji = "🎁",
                title = stringResource(R.string.onboarding_feature_vault_title),
                subtitle = stringResource(R.string.onboarding_feature_vault_sub),
            )

            Spacer(Modifier.height(20.dp))

            SensoryOptionCard(
                checked = sensoryFriendly,
                onToggle = { sensoryFriendly = !sensoryFriendly },
            )

            Spacer(Modifier.height(28.dp))

            PrimaryButton(
                text = stringResource(R.string.onboarding_start),
                onClick = { onStart(sensoryFriendly) },
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun OnboardingFeature(
    emoji: String,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBlue)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CardPeach),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
    }
}

@Composable
private fun SensoryOptionCard(
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardPeach)
            .clickable(onClick = onToggle)
            .padding(18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(
                    color = if (checked) Lavender else LavenderSoft,
                    shape = RoundedCornerShape(7.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                CheckIcon(tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.onboarding_sensory_title),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.onboarding_sensory_sub),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
    }
}
