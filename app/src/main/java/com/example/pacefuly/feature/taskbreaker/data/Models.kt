package com.example.pacefuly.feature.taskbreaker.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BreakdownRequest(
    val task: String,
)

@Serializable
data class SubBreakdownRequest(
    val task: String,
    val step: String,
    val prevStep: String = "",
)

@Serializable
data class BreakdownResponse(
    val allowed: Boolean = false,
    val title: String? = null,
    val steps: List<StepDto> = emptyList(),
    val encouragement: String? = null,
    val reason: String? = null,
)

@Serializable
data class StepDto(
    val title: String = "",
    val duration: Int = 5,
)

@Serializable
data class SubBreakdownResponse(
    val allowed: Boolean = false,
    val subSteps: List<StepDto> = emptyList(),
    val reason: String? = null,
)

@Serializable
data class ErrorResponse(
    val error: String? = null,
)

@Serializable
data class HealthResponse(
    val ok: Boolean = false,
    @SerialName("model") val model: String? = null,
)
