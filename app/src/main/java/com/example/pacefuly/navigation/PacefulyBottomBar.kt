package com.example.pacefuly.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.HeartIcon
import com.example.pacefuly.core.designsystem.HomeIcon
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.PeopleIcon
import com.example.pacefuly.core.designsystem.ProfileIcon
import com.example.pacefuly.core.designsystem.SurfaceElevated

enum class HomeTab(val labelRes: Int) {
    Home(R.string.tab_home),
    FocusRoom(R.string.tab_focus),
    EmpathyAi(R.string.tab_empathy),
    Profile(R.string.tab_profile),
}

@Composable
fun PacefulyBottomBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 55.dp, topEnd = 55.dp))
            .background(SurfaceElevated)
            .navigationBarsPadding()
            .padding(top = 18.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeTab.entries.forEach { tab ->
                TabItem(
                    tab = tab,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: HomeTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (selected) Lavender else Ink
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .then(
                    if (selected) Modifier.background(Lavender.copy(alpha = 0.12f))
                    else Modifier,
                ),
            contentAlignment = Alignment.Center,
        ) {
            when (tab) {
                HomeTab.Home -> HomeIcon(tint)
                HomeTab.FocusRoom -> PeopleIcon(tint)
                HomeTab.EmpathyAi -> HeartIcon(tint)
                HomeTab.Profile -> ProfileIcon(tint)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(tab.labelRes),
            style = MaterialTheme.typography.bodySmall,
            color = tint,
        )
    }
}
