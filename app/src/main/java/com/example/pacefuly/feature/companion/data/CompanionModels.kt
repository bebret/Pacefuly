package com.example.pacefuly.feature.companion.data

import kotlinx.serialization.Serializable

@Serializable
enum class ChatRole { User, Companion }

@Serializable
data class ChatMessage(
    val role: ChatRole,
    val content: String,
)

@Serializable
data class CompanionApiMessage(
    val role: String,
    val content: String,
)

@Serializable
data class CompanionChatRequest(
    val messages: List<CompanionApiMessage>,
    val name: String? = null,
)

@Serializable
data class AvatarGenerateRequest(
    val prompt: String,
)

@Serializable
data class AvatarGenerateResponse(
    val image: String? = null,
    val mime: String? = null,
)

@Serializable
data class CompanionStreamChunk(
    val text: String? = null,
    val error: String? = null,
    val done: Boolean = false,
)

@Serializable
internal data class CompanionErrorResponse(
    val error: String? = null,
)
