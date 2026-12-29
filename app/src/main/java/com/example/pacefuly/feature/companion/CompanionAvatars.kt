package com.example.pacefuly.feature.companion

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.pacefuly.R
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatar

data class AvatarPreset(
    val id: String,
    val name: String,
    val emoji: String? = null,
    @DrawableRes val imageRes: Int? = null,
    val imagePath: String? = null,
    val background: Color,
)

object CompanionAvatars {

    val presets: List<AvatarPreset> = listOf(
        AvatarPreset(
            id = CompanionStore.DEFAULT_AVATAR_ID,
            name = "Lily",
            imageRes = R.drawable.ic_companion_lily,
            background = Color(0xFFE7DEFF),
        ),
        AvatarPreset(
            id = "mochi",
            name = "Mochi",
            emoji = "🐱",
            background = Color(0xFFFFEADB),
        ),
        AvatarPreset(
            id = "kopi",
            name = "Kopi",
            emoji = "☕",
            background = Color(0xFFFFF1D9),
        ),
        AvatarPreset(
            id = "awan",
            name = "Awan",
            emoji = "☁️",
            background = Color(0xFFDDEBFF),
        ),
    )

    fun byId(id: String): AvatarPreset =
        presets.firstOrNull { it.id == id } ?: presets.first()

    fun customId(customId: String): String = "custom_$customId"

    fun all(custom: List<CustomAvatar>, pathOf: (String) -> String): List<AvatarPreset> =
        presets + custom.map { it.toPreset(pathOf(it.fileName)) }

    fun find(
        id: String,
        custom: List<CustomAvatar>,
        pathOf: (String) -> String,
    ): AvatarPreset = all(custom, pathOf).firstOrNull { it.id == id } ?: presets.first()

    private fun CustomAvatar.toPreset(path: String): AvatarPreset = AvatarPreset(
        id = customId(id),
        name = name.ifBlank { "Teman" },
        imagePath = path,
        background = Color(0xFFEDE6FF),
    )
}
