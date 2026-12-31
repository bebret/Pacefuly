package com.example.pacefuly.feature.companion

import android.graphics.BitmapFactory
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.session.SessionStore
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.CardPeach
import com.example.pacefuly.core.designsystem.CompanionBubbleUser
import com.example.pacefuly.core.designsystem.CompanionText
import com.example.pacefuly.core.designsystem.Coral
import com.example.pacefuly.core.designsystem.ErrorBackground
import com.example.pacefuly.core.designsystem.ErrorText
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SendIcon
import com.example.pacefuly.core.designsystem.SurfaceBackground
import com.example.pacefuly.feature.companion.data.ChatRole
import com.example.pacefuly.feature.companion.data.CustomAvatar
import com.example.pacefuly.feature.companion.data.CustomAvatarStore

@Composable
fun CompanionScreen(
    onBack: () -> Unit,
    onOpenPremium: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: CompanionViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val lastMessage = state.messages.lastOrNull()
    val avatar = CompanionAvatars.find(
        id = state.avatarId,
        custom = state.customAvatars,
        pathOf = CustomAvatarStore::filePath,
    )
    var showAvatarPicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.messages.size, lastMessage?.content?.length) {
        if (state.messages.isNotEmpty()) {
            listState.scrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .navigationBarsPadding()
            .imePadding(),
    ) {
        CompanionHeader(
            avatar = avatar,
            onBack = onBack,
            onAvatarClick = { showAvatarPicker = true },
            modifier = Modifier.statusBarsPadding(),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.messages.isEmpty()) {
                item {
                    CompanionRow(
                        avatar = avatar,
                        text = stringResource(R.string.companion_welcome, avatar.name),
                    )
                }
            }
            itemsIndexed(state.messages) { index, message ->
                if (message.role == ChatRole.User) {
                    UserBubble(text = message.content)
                } else {
                    val isTyping = state.isStreaming && index == state.messages.lastIndex
                    CompanionRow(
                        avatar = avatar,
                        text = message.content,
                        isTyping = isTyping,
                    )
                }
            }
        }

        if (state.error != null) {
            ErrorBanner(
                message = state.error.orEmpty(),
                canRetry = state.canRetry && !state.paywall,
                onRetry = { viewModel.onEvent(CompanionEvent.Retry) },
                showUpgrade = state.paywall,
                onUpgrade = onOpenPremium,
            )
        }

        CompanionInputBar(
            value = state.input,
            canSend = state.canSend,
            onValueChange = { viewModel.onEvent(CompanionEvent.InputChanged(it)) },
            onSend = { viewModel.onEvent(CompanionEvent.Send) },
        )
    }

    if (showAvatarPicker) {
        AvatarPickerDialog(
            selectedId = state.avatarId,
            customAvatars = state.customAvatars,
            onSelect = { id -> viewModel.onEvent(CompanionEvent.SelectAvatar(id)) },
            onDeleteCustom = { id -> viewModel.onEvent(CompanionEvent.DeleteCustomAvatar(id)) },
            onOpenGenerator = {
                showAvatarPicker = false
                viewModel.onEvent(CompanionEvent.OpenAvatarGenerator)
            },
            onDismiss = { showAvatarPicker = false },
        )
    }

    if (state.showAvatarGenerator) {
        AvatarGeneratorDialog(
            isGenerating = state.isGeneratingAvatar,
            draft = state.avatarDraft,
            error = state.avatarGeneratorError,
            onGenerate = { name, prompt ->
                viewModel.onEvent(CompanionEvent.GenerateAvatar(name, prompt))
            },
            onUse = { viewModel.onEvent(CompanionEvent.SaveGeneratedAvatar) },
            onDismiss = { viewModel.onEvent(CompanionEvent.CloseAvatarGenerator) },
            showPaywall = state.avatarPaywall,
            onOpenPremium = onOpenPremium,
        )
    }
}

@Composable
private fun CompanionHeader(
    avatar: AvatarPreset,
    onBack: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            BackArrowIcon(tint = Ink)
        }
        Spacer(Modifier.width(8.dp))
        CompanionAvatar(
            preset = avatar,
            size = 54.dp,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onAvatarClick),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.companion_title_with_name, avatar.name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.companion_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Ink,
            )
        }
    }
}

@Composable
private fun AvatarPickerDialog(
    selectedId: String,
    customAvatars: List<CustomAvatar>,
    onSelect: (String) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onOpenGenerator: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(SurfaceBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.companion_avatar_picker_title),
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.companion_avatar_picker_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CompanionAvatars.presets.forEach { preset ->
                    val selected = preset.id == selectedId
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) Lavender.copy(alpha = 0.12f) else Color.Transparent,
                            )
                            .clickable {
                                onSelect(preset.id)
                                onDismiss()
                            }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .then(
                                    if (selected) {
                                        Modifier.border(2.dp, Lavender, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(3.dp),
                        ) {
                            CompanionAvatar(preset = preset, size = 52.dp, showRing = false)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) Lavender else Ink,
                        )
                    }
                }
            }

            if (customAvatars.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.companion_avatar_custom_section),
                    style = MaterialTheme.typography.labelMedium,
                    color = Muted,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    customAvatars.forEach { custom ->
                        val customId = CompanionAvatars.customId(custom.id)
                        val selected = customId == selectedId
                        val preset = CompanionAvatars.find(
                            id = customId,
                            custom = customAvatars,
                            pathOf = CustomAvatarStore::filePath,
                        )
                        Column(
                            modifier = Modifier
                                .width(74.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) Lavender.copy(alpha = 0.12f) else Color.Transparent,
                                )
                                .clickable {
                                    onSelect(customId)
                                    onDismiss()
                                }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.dp, Lavender, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .padding(3.dp),
                                ) {
                                    CompanionAvatar(
                                        preset = preset,
                                        size = 50.dp,
                                        showRing = false,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Coral)
                                        .clickable { onDeleteCustom(custom.id) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "×",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) Lavender else Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardPeach)
                    .clickable(onClick = onOpenGenerator)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBlue),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "✨", fontSize = 18.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.companion_avatar_generator_entry),
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.companion_avatar_generator_entry_sub),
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

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.companion_avatar_picker_close),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun AvatarGeneratorDialog(
    isGenerating: Boolean,
    draft: AvatarDraft?,
    error: String?,
    onGenerate: (name: String, prompt: String) -> Unit,
    onUse: () -> Unit,
    onDismiss: () -> Unit,
    showPaywall: Boolean = false,
    onOpenPremium: () -> Unit = {},
) {
    var name by rememberSaveable { mutableStateOf("") }
    var prompt by rememberSaveable { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(SurfaceBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.companion_avatar_generator_title),
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.companion_avatar_generator_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(16.dp))

            if (draft != null) {
                val bitmap = remember(draft.bytes) {
                    BitmapFactory.decodeByteArray(draft.bytes, 0, draft.bytes.size)
                        ?.asImageBitmap()
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .clip(CircleShape)
                            .background(CardBlue)
                            .border(2.dp, Lavender, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = stringResource(
                                    R.string.cd_companion_avatar,
                                    draft.name,
                                ),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = draft.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "\"${draft.prompt}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = stringResource(R.string.companion_avatar_use),
                    onClick = onUse,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.companion_avatar_regenerate),
                    style = MaterialTheme.typography.labelMedium,
                    color = Lavender,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isGenerating) {
                            onGenerate(
                                name.trim().ifBlank { draft.name },
                                prompt.trim().ifBlank { draft.prompt },
                            )
                        }
                        .padding(vertical = 10.dp),
                )
            } else {
                Text(
                    text = stringResource(R.string.companion_avatar_name_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink,
                )
                Spacer(Modifier.height(6.dp))
                GeneratorField(
                    value = name,
                    onValueChange = { name = it.take(20) },
                    hint = stringResource(R.string.companion_avatar_name_hint),
                    singleLine = true,
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.companion_avatar_prompt_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink,
                )
                Spacer(Modifier.height(6.dp))
                GeneratorField(
                    value = prompt,
                    onValueChange = { if (it.length <= 300) prompt = it },
                    hint = stringResource(R.string.companion_avatar_prompt_hint),
                    singleLine = false,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.companion_avatar_prompt_count, prompt.length),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ErrorBackground)
                            .padding(12.dp),
                    ) {
                        Column {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorText,
                            )
                            if (showPaywall) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.premium_open),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Lavender,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onOpenPremium)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (isGenerating) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Lavender,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.companion_avatar_generating),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderSoft,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }

                PrimaryButton(
                    text = stringResource(R.string.companion_avatar_generate),
                    onClick = { onGenerate(name, prompt) },
                    enabled = prompt.isNotBlank() && !isGenerating,
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.companion_avatar_cancel),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun GeneratorField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    singleLine: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldBackground, RoundedCornerShape(18.dp))
            .border(1.dp, LavenderSoft, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        if (value.isEmpty()) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 4,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink),
            cursorBrush = SolidColor(Lavender),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun UserBubble(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CompanionBubbleUser)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = CompanionText,
            )
        }
    }
}

@Composable
private fun CompanionRow(
    avatar: AvatarPreset,
    text: String,
    modifier: Modifier = Modifier,
    isTyping: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        CompanionAvatar(preset = avatar, size = 34.dp)
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(LavenderSoft)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (isTyping && text.isEmpty()) {
                TypingDots(modifier = Modifier.padding(vertical = 4.dp))
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CompanionText,
                )
            }
        }
    }
}

@Composable
private fun TypingDots(modifier: Modifier = Modifier) {
    val sensoryFriendly = remember { SessionStore.sensoryFriendly() }
    if (sensoryFriendly) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CompanionText.copy(alpha = 0.5f)),
                )
            }
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(450, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(index * 150),
                ),
                label = "dot$index",
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(CompanionText.copy(alpha = alpha)),
            )
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    showUpgrade: Boolean = false,
    onUpgrade: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ErrorBackground)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ErrorText,
            modifier = Modifier.weight(1f),
        )
        if (canRetry) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.companion_retry),
                style = MaterialTheme.typography.labelMedium,
                color = Lavender,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onRetry)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        if (showUpgrade) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.premium_open),
                style = MaterialTheme.typography.labelMedium,
                color = Lavender,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onUpgrade)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun CompanionInputBar(
    value: String,
    canSend: Boolean,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .background(FieldBackground, RoundedCornerShape(24.dp))
                .border(1.dp, LavenderSoft, RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 13.dp),
        ) {
            if (value.isEmpty()) {
                Text(
                    text = stringResource(R.string.companion_input_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink),
                cursorBrush = SolidColor(Lavender),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (canSend) Lavender else Lavender.copy(alpha = 0.4f))
                .clickable(enabled = canSend, onClick = onSend),
            contentAlignment = Alignment.Center,
        ) {
            SendIcon(tint = Color.White)
        }
    }
}
