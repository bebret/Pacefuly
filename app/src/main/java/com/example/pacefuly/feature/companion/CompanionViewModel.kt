package com.example.pacefuly.feature.companion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pacefuly.feature.companion.data.ChatMessage
import com.example.pacefuly.feature.companion.data.ChatRole
import com.example.pacefuly.feature.companion.data.CompanionRepository
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatar
import com.example.pacefuly.feature.companion.data.CustomAvatarStore
import com.example.pacefuly.feature.premium.data.PremiumStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AvatarDraft(
    val name: String,
    val prompt: String,
    val bytes: ByteArray,
)

data class CompanionUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val avatarId: String = CompanionStore.DEFAULT_AVATAR_ID,
    val customAvatars: List<CustomAvatar> = emptyList(),
    val isStreaming: Boolean = false,
    val error: String? = null,
    val paywall: Boolean = false,
    val showAvatarGenerator: Boolean = false,
    val isGeneratingAvatar: Boolean = false,
    val avatarDraft: AvatarDraft? = null,
    val avatarGeneratorError: String? = null,
    val avatarPaywall: Boolean = false,
) {
    val canSend: Boolean
        get() = input.isNotBlank() && !isStreaming

    val canRetry: Boolean
        get() = !isStreaming && messages.any { it.role == ChatRole.User }
}

sealed interface CompanionEvent {
    data class InputChanged(val value: String) : CompanionEvent
    data object Send : CompanionEvent
    data object Retry : CompanionEvent
    data object DismissError : CompanionEvent
    data class SelectAvatar(val id: String) : CompanionEvent
    data class DeleteCustomAvatar(val id: String) : CompanionEvent
    data object OpenAvatarGenerator : CompanionEvent
    data object CloseAvatarGenerator : CompanionEvent
    data class GenerateAvatar(val name: String, val prompt: String) : CompanionEvent
    data object SaveGeneratedAvatar : CompanionEvent
}

class CompanionViewModel(
    private val repository: CompanionRepository = CompanionRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CompanionUiState(
            messages = CompanionStore.history.value,
            avatarId = CompanionStore.avatarId.value,
            customAvatars = CustomAvatarStore.avatars.value,
        ),
    )
    val uiState: StateFlow<CompanionUiState> = _uiState.asStateFlow()

    private var streamJob: Job? = null
    private var avatarJob: Job? = null

    fun onEvent(event: CompanionEvent) {
        when (event) {
            is CompanionEvent.InputChanged ->
                _uiState.update { it.copy(input = event.value, error = null, paywall = false) }

            CompanionEvent.Send -> send()

            CompanionEvent.Retry -> retry()

            CompanionEvent.DismissError ->
                _uiState.update { it.copy(error = null, paywall = false) }

            is CompanionEvent.SelectAvatar -> {
                CompanionStore.selectAvatar(event.id)
                _uiState.update { it.copy(avatarId = CompanionStore.avatarId.value) }
            }

            is CompanionEvent.DeleteCustomAvatar -> deleteCustomAvatar(event.id)

            CompanionEvent.OpenAvatarGenerator ->
                _uiState.update {
                    it.copy(
                        showAvatarGenerator = true,
                        avatarDraft = null,
                        avatarGeneratorError = null,
                        avatarPaywall = false,
                    )
                }

            CompanionEvent.CloseAvatarGenerator -> {
                avatarJob?.cancel()
                _uiState.update {
                    it.copy(
                        showAvatarGenerator = false,
                        isGeneratingAvatar = false,
                        avatarDraft = null,
                        avatarGeneratorError = null,
                        avatarPaywall = false,
                    )
                }
            }

            is CompanionEvent.GenerateAvatar -> generateAvatar(event.name, event.prompt)

            CompanionEvent.SaveGeneratedAvatar -> saveGeneratedAvatar()
        }
    }

    private fun send() {
        val state = _uiState.value
        if (!state.canSend) return

        val text = state.input.trim()
        if (text.isEmpty()) return

        if (PremiumStore.remainingCompanionMessages() == 0) {
            _uiState.update {
                it.copy(error = COMPANION_QUOTA_MESSAGE, paywall = true)
            }
            return
        }

        PremiumStore.consumeCompanionMessage()
        val base = state.messages + ChatMessage(ChatRole.User, text)
        _uiState.update { it.copy(input = "", error = null, paywall = false) }
        stream(
            apiHistory = apiHistoryFor(base),
            pending = base + ChatMessage(ChatRole.Companion, ""),
            companionName = currentAvatarName(),
        )
    }

    private fun retry() {
        val state = _uiState.value
        if (!state.canRetry || state.paywall) return

        // Buang balasan companion yang gagal/terpotong sebelum meminta ulang.
        val base = state.messages.dropLastWhile { it.role == ChatRole.Companion }
        if (base.isEmpty()) return

        stream(
            apiHistory = apiHistoryFor(base),
            pending = base + ChatMessage(ChatRole.Companion, ""),
            companionName = currentAvatarName(),
        )
    }

    private fun generateAvatar(name: String, prompt: String) {
        val state = _uiState.value
        if (state.isGeneratingAvatar) return

        val cleanPrompt = prompt.trim()
        val cleanName = name.trim().ifBlank { "Teman" }.take(20)
        if (cleanPrompt.length < 3) {
            _uiState.update {
                it.copy(
                    avatarGeneratorError = "Tulis dulu avatar seperti apa yang kamu mau, ya.",
                    avatarPaywall = false,
                )
            }
            return
        }

        if (PremiumStore.remainingAvatarGenerations() == 0) {
            _uiState.update {
                it.copy(
                    avatarGeneratorError = AVATAR_QUOTA_MESSAGE,
                    avatarPaywall = true,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isGeneratingAvatar = true,
                avatarDraft = null,
                avatarGeneratorError = null,
                avatarPaywall = false,
            )
        }

        avatarJob = viewModelScope.launch {
            val outcome = repository.generateAvatar(cleanPrompt)
            outcome.fold(
                onSuccess = { bytes ->
                    PremiumStore.consumeAvatarGeneration()
                    _uiState.update {
                        it.copy(
                            isGeneratingAvatar = false,
                            avatarDraft = AvatarDraft(cleanName, cleanPrompt, bytes),
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isGeneratingAvatar = false,
                            avatarGeneratorError = e.message
                                ?: "Gagal membuat avatar. Coba lagi, ya.",
                        )
                    }
                },
            )
        }
    }

    private fun saveGeneratedAvatar() {
        val draft = _uiState.value.avatarDraft ?: return
        val saved = CustomAvatarStore.add(draft.name, draft.prompt, draft.bytes)
        if (saved == null) {
            _uiState.update {
                it.copy(avatarGeneratorError = "Gagal menyimpan avatar. Coba lagi, ya.")
            }
            return
        }
        val id = CompanionAvatars.customId(saved.id)
        CompanionStore.selectAvatar(id)
        _uiState.update { state ->
            state.copy(
                customAvatars = CustomAvatarStore.avatars.value,
                avatarId = CompanionStore.avatarId.value,
                showAvatarGenerator = false,
                avatarDraft = null,
                avatarGeneratorError = null,
            )
        }
    }

    private fun deleteCustomAvatar(id: String) {
        CustomAvatarStore.remove(id)
        if (CompanionStore.avatarId.value == CompanionAvatars.customId(id)) {
            CompanionStore.selectAvatar(CompanionStore.DEFAULT_AVATAR_ID)
        }
        _uiState.update {
            it.copy(
                customAvatars = CustomAvatarStore.avatars.value,
                avatarId = CompanionStore.avatarId.value,
            )
        }
    }

    private fun currentAvatarName(): String {
        val state = _uiState.value
        CompanionAvatars.presets.firstOrNull { it.id == state.avatarId }?.let { return it.name }
        val custom = state.customAvatars.firstOrNull {
            CompanionAvatars.customId(it.id) == state.avatarId
        }
        return custom?.name?.takeIf { it.isNotBlank() } ?: "Lily"
    }

    private fun stream(
        apiHistory: List<ChatMessage>,
        pending: List<ChatMessage>,
        companionName: String,
    ) {
        streamJob?.cancel()
        _uiState.update { it.copy(messages = pending, isStreaming = true, error = null) }

        streamJob = viewModelScope.launch {
            val reply = StringBuilder()
            try {
                repository.streamReply(apiHistory, companionName).collect { delta ->
                    reply.append(delta)
                    updateLastCompanion(reply.toString())
                }
                val finalMessages = _uiState.value.messages.filterNot {
                    it.role == ChatRole.Companion && it.content.isBlank()
                }
                CompanionStore.save(finalMessages)
                _uiState.update { it.copy(messages = finalMessages, isStreaming = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val cleaned = _uiState.value.messages.filterNot {
                    it.role == ChatRole.Companion && it.content.isBlank()
                }
                CompanionStore.save(cleaned)
                _uiState.update {
                    it.copy(
                        messages = cleaned,
                        isStreaming = false,
                        error = e.message ?: "Terjadi kesalahan. Coba lagi, ya.",
                    )
                }
            }
        }
    }

    private fun updateLastCompanion(content: String) {
        _uiState.update { state ->
            val updated = state.messages.mapIndexed { index, message ->
                if (index == state.messages.lastIndex && message.role == ChatRole.Companion) {
                    message.copy(content = content)
                } else {
                    message
                }
            }
            state.copy(messages = updated)
        }
    }

    private fun apiHistoryFor(messages: List<ChatMessage>): List<ChatMessage> =
        messages.filter { it.content.isNotBlank() }.takeLast(MAX_HISTORY_FOR_AI)

    private companion object {
        const val MAX_HISTORY_FOR_AI = 20
        const val COMPANION_QUOTA_MESSAGE =
            "Kuota pesan AI Companion hari ini sudah habis. Besok bisa lanjut lagi, " +
                "atau buka Pacefuly Premium untuk tanpa batas."
        const val AVATAR_QUOTA_MESSAGE =
            "Kuota avatar kustom Free sudah terpakai. " +
                "Buka Pacefuly Premium untuk membuat avatar tanpa batas."
    }
}
