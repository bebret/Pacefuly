package com.example.pacefuly.feature.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.AccentOrange
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.Coral
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.MoonIcon
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.OutlineSoft
import com.example.pacefuly.core.designsystem.PacefulyTheme
import com.example.pacefuly.core.designsystem.PurpleBackground
import com.example.pacefuly.core.designsystem.SunIcon
import com.example.pacefuly.core.designsystem.SurfaceElevated
import com.example.pacefuly.feature.premium.data.PremiumTier

@Composable
fun ProfileScreen(
    displayName: String,
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier,
    premiumTier: PremiumTier = PremiumTier.Free,
    trialDaysLeft: Int = 0,
    onOpenPremium: () -> Unit = {},
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val toggleDescription = stringResource(R.string.cd_toggle_dark_mode)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(40.dp))

        Text(
            text = "Profil",
            style = MaterialTheme.typography.headlineLarge,
            color = Ink,
        )

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CardBlue)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(CardPeach),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.il_cat_sit),
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                )
            }
            Spacer(Modifier.size(16.dp))
            Column {
                Text(
                    text = displayName.ifBlank { "Sahabat Pacefuly" },
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Text(
                    text = "Terima kasih sudah menemani ritmemu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceElevated.copy(alpha = 0.85f))
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(R.string.profile_appearance_title),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onToggleDarkMode)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_dark_mode),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = Ink,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            if (darkMode) R.string.profile_dark_mode_on
                            else R.string.profile_dark_mode_off,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CardBlue)
                        .border(1.dp, OutlineSoft, CircleShape)
                        .semantics {
                            contentDescription = toggleDescription
                            role = Role.Switch
                        }
                        .clickable(onClick = onToggleDarkMode),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = darkMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "themeIcon",
                    ) { isDark ->
                        if (isDark) {
                            SunIcon(tint = AccentOrange, modifier = Modifier.size(24.dp))
                        } else {
                            MoonIcon(tint = Lavender, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        PremiumPlanCard(
            tier = premiumTier,
            trialDaysLeft = trialDaysLeft,
            onClick = onOpenPremium,
        )

        Spacer(Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceElevated.copy(alpha = 0.75f))
                .padding(20.dp),
        ) {
            Text(
                text = "Tentang sesi",
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Kamu sudah masuk di perangkat ini. Aplikasi akan membuka Beranda " +
                    "langsung saat dibuka lagi, tanpa perlu login ulang.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }

        Spacer(Modifier.height(26.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Coral.copy(alpha = 0.12f))
                .border(1.5.dp, Coral.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .clickable(onClick = onSignOut)
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Keluar Akun",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Coral,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "Kamu bisa masuk lagi kapan saja. Progres tetap tersimpan di perangkat.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, Coral.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .clickable { showDeleteDialog = true }
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.profile_delete_account),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Coral,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.profile_delete_hint),
            style = MaterialTheme.typography.bodySmall,
            color = Muted.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(40.dp))
    }

    if (showDeleteDialog) {
        DeleteAccountDialog(
            onConfirm = {
                showDeleteDialog = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun PremiumPlanCard(
    tier: PremiumTier,
    trialDaysLeft: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardBlue)
            .clickable(onClick = onClick)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardPeach),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "✨", fontSize = 22.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.premium_profile_title),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = when (tier) {
                    PremiumTier.Free -> stringResource(R.string.premium_profile_free)
                    PremiumTier.Trial -> stringResource(R.string.premium_profile_trial, trialDaysLeft)
                    PremiumTier.Premium -> stringResource(R.string.premium_profile_premium)
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Lavender,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.premium_profile_sub),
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

@Composable
private fun DeleteAccountDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.delete_account_title),
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.delete_account_body),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Coral)
                    .clickable(onClick = onConfirm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.delete_account_confirm),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.delete_account_cancel),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            )
        }
    }
}

@Preview(name = "Profile Light", widthDp = 400, heightDp = 860)
@Composable
private fun ProfileScreenLightPreview() {
    PacefulyTheme(darkTheme = false) {
        Box(Modifier.fillMaxSize().background(PurpleBackground)) {
            ProfileScreen(
                displayName = "Lily",
                darkMode = false,
                onToggleDarkMode = {},
                onSignOut = {},
                onDeleteAccount = {},
            )
        }
    }
}

@Preview(name = "Profile Dark", widthDp = 400, heightDp = 860)
@Composable
private fun ProfileScreenDarkPreview() {
    PacefulyTheme(darkTheme = true) {
        Box(Modifier.fillMaxSize().background(PurpleBackground)) {
            ProfileScreen(
                displayName = "Lily",
                darkMode = true,
                onToggleDarkMode = {},
                onSignOut = {},
                onDeleteAccount = {},
            )
        }
    }
}
