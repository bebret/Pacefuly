package com.example.pacefuly.feature.companion

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.LavenderSoft

@Composable
fun CompanionAvatar(
    preset: AvatarPreset,
    size: Dp,
    modifier: Modifier = Modifier,
    showRing: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(preset.background)
            .then(
                if (showRing) Modifier.border(1.5.dp, LavenderSoft, CircleShape) else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val description = stringResource(R.string.cd_companion_avatar, preset.name)
        when {
            preset.imagePath != null -> {
                val bitmap = remember(preset.imagePath) {
                    runCatching { BitmapFactory.decodeFile(preset.imagePath) }
                        .getOrNull()
                        ?.asImageBitmap()
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = description,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(text = "🙂", fontSize = (size.value * 0.48f).sp)
                }
            }

            preset.imageRes != null -> {
                Image(
                    painter = painterResource(preset.imageRes),
                    contentDescription = description,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            else -> {
                Text(
                    text = preset.emoji.orEmpty(),
                    fontSize = (size.value * 0.48f).sp,
                )
            }
        }
    }
}
