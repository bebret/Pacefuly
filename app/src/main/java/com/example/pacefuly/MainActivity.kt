package com.example.pacefuly

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pacefuly.core.designsystem.PacefulyTheme
import com.example.pacefuly.core.designsystem.ThemeStore
import com.example.pacefuly.core.session.SessionStore
import com.example.pacefuly.feature.auth.data.AuthStore
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatarStore
import com.example.pacefuly.feature.focus.data.FocusTimerStore
import com.example.pacefuly.feature.premium.data.PremiumBilling
import com.example.pacefuly.feature.premium.data.PremiumStore
import com.example.pacefuly.feature.taskbreaker.data.TaskPlanStore
import com.example.pacefuly.feature.vault.data.VaultStore
import com.example.pacefuly.navigation.PacefulyApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ThemeStore.init(this)
        SessionStore.init(this)
        AuthStore.init(this)
        VaultStore.init(this)
        CompanionStore.init(this)
        CustomAvatarStore.init(this)
        TaskPlanStore.init(this)
        FocusTimerStore.init(this)
        PremiumStore.init(this)
        PremiumBilling.init(this)
        VaultStore.openApp()
        setContent {
            val darkMode by ThemeStore.isDarkMode.collectAsStateWithLifecycle()

            DisposableEffect(darkMode) {
                val style = if (darkMode) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = style,
                    navigationBarStyle = style,
                )
                onDispose {}
            }

            PacefulyTheme(darkTheme = darkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PacefulyApp()
                }
            }
        }
    }
}
