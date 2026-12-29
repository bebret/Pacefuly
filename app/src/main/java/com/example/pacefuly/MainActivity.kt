package com.example.pacefuly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.pacefuly.core.designsystem.PacefulyTheme
import com.example.pacefuly.core.session.SessionStore
import com.example.pacefuly.feature.companion.data.CompanionStore
import com.example.pacefuly.feature.companion.data.CustomAvatarStore
import com.example.pacefuly.feature.taskbreaker.data.TaskPlanStore
import com.example.pacefuly.feature.vault.data.VaultStore
import com.example.pacefuly.navigation.PacefulyApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        SessionStore.init(this)
        VaultStore.init(this)
        CompanionStore.init(this)
        CustomAvatarStore.init(this)
        TaskPlanStore.init(this)
        VaultStore.openApp()
        setContent {
            PacefulyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PacefulyApp()
                }
            }
        }
    }
}
