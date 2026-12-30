package com.example.pacefuly.feature.vault

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.AccentOrange
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.HeartIcon
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.StarIcon
import com.example.pacefuly.core.designsystem.SurfaceBackground
import com.example.pacefuly.core.designsystem.SurfaceElevated
import com.example.pacefuly.core.designsystem.Track
import com.example.pacefuly.feature.vault.data.LevelInfo
import com.example.pacefuly.feature.vault.data.VaultKind
import com.example.pacefuly.feature.vault.data.VaultRarity

@Composable
fun VaultScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VaultViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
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

            LevelCard(level = state.level)

            Spacer(Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.vault_collection_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(
                        R.string.vault_collection_count,
                        state.unlockedCount,
                        state.totalCount,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }

            Spacer(Modifier.height(12.dp))

            KindChips(
                selected = state.selectedKind,
                onSelect = { viewModel.onEvent(VaultEvent.SelectKind(it)) },
            )

            Spacer(Modifier.height(16.dp))

            state.items.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEach { item ->
                        CollectibleCard(
                            item = item,
                            onClick = { viewModel.onEvent(VaultEvent.SelectItem(item.collectible.id)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(6.dp))
            NoShameCard()
            Spacer(Modifier.height(32.dp))
        }

        state.selectedItem?.let { item ->
            ItemDetailDialog(
                item = item,
                onDismiss = { viewModel.onEvent(VaultEvent.DismissItem) },
            )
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
            text = stringResource(R.string.vault_title),
            style = MaterialTheme.typography.titleMedium,
            color = Muted,
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.size(44.dp))
    }
}

@Composable
private fun LevelCard(level: LevelInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(CardBlue)
            .padding(22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(Lavender),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "LV",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f),
                        lineHeight = 14.sp,
                    )
                    Text(
                        text = level.level.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        lineHeight = 26.sp,
                    )
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = level.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.vault_xp_total, level.totalXp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }

            StarIcon(tint = AccentOrange)
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Track.copy(alpha = 0.35f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(level.progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Lavender),
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(
                    R.string.vault_xp_progress,
                    level.xpIntoLevel,
                    level.xpForNextLevel,
                ),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Lavender,
            )
            Text(
                text = stringResource(
                    R.string.vault_xp_to_next,
                    level.xpRemaining,
                    level.level + 1,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(LavenderSoft),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.vault_no_streak),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
    }
}

@Composable
private fun KindChips(
    selected: VaultKind,
    onSelect: (VaultKind) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        VaultKind.entries.forEach { kind ->
            val isSelected = kind == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) Lavender else FieldBackground)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) Lavender else LavenderSoft.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(999.dp),
                    )
                    .clickable { onSelect(kind) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
            ) {
                Text(
                    text = kind.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Color.White else Ink,
                )
            }
        }
    }
}

@Composable
private fun CollectibleCard(
    item: VaultItemUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlocked = item.unlocked
    Column(
        modifier = modifier
            .height(168.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (unlocked) CardBlue else SurfaceElevated.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(if (unlocked) CardPeach else FieldBackground),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = item.collectible.emoji,
                fontSize = 28.sp,
                modifier = Modifier.alpha(if (unlocked) 1f else 0.25f),
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (unlocked) item.collectible.name
            else stringResource(R.string.vault_locked_name),
            style = MaterialTheme.typography.titleMedium,
            color = if (unlocked) Ink else Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        RarityPill(item.collectible.rarity)
    }
}

@Composable
private fun RarityPill(rarity: VaultRarity) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(rarityColor(rarity))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        Text(
            text = rarity.label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            lineHeight = 15.sp,
        )
    }
}

@Composable
private fun rarityColor(rarity: VaultRarity): Color = when (rarity) {
    VaultRarity.Common -> LavenderSoft
    VaultRarity.Rare -> Lavender
    VaultRarity.Epic -> AccentOrange
}

@Composable
private fun NoShameCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardPeach)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeartIcon(tint = LavenderSoft, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.vault_no_shame_title),
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.vault_no_shame_body),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
        )
    }
}

@Composable
private fun ItemDetailDialog(
    item: VaultItemUi,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(if (item.unlocked) CardPeach else FieldBackground),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.collectible.emoji,
                    fontSize = 44.sp,
                    modifier = Modifier.alpha(if (item.unlocked) 1f else 0.25f),
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = if (item.unlocked) item.collectible.name
                else stringResource(R.string.vault_locked_name),
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(8.dp))

            RarityPill(item.collectible.rarity)

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (item.unlocked) item.collectible.description
                else stringResource(R.string.vault_item_locked_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(22.dp))

            PrimaryButton(
                text = stringResource(R.string.vault_item_close),
                onClick = onDismiss,
            )
        }
    }
}
