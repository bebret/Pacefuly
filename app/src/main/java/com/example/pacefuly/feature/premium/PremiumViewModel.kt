package com.example.pacefuly.feature.premium

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pacefuly.feature.premium.data.BillingUiState
import com.example.pacefuly.feature.premium.data.PremiumBilling
import com.example.pacefuly.feature.premium.data.PremiumRules
import com.example.pacefuly.feature.premium.data.PremiumSnapshot
import com.example.pacefuly.feature.premium.data.PremiumStore
import com.example.pacefuly.feature.premium.data.PremiumTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class PremiumUiState(
    val tier: PremiumTier = PremiumTier.Free,
    val trialStarted: Boolean = false,
    val trialDaysLeft: Int = 0,
    val trialEnded: Boolean = false,
    val billing: BillingUiState = BillingUiState(),
    val message: String? = null,
)

sealed interface PremiumEvent {
    data object StartTrial : PremiumEvent
    data class Subscribe(val activity: Activity) : PremiumEvent
    data object RestorePurchases : PremiumEvent
    data object DismissMessage : PremiumEvent
}

class PremiumViewModel : ViewModel() {

    private val localMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PremiumUiState> = combine(
        PremiumStore.state,
        PremiumBilling.state,
        localMessage,
    ) { snapshot, billing, message ->
        toUiState(snapshot, billing, message)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = toUiState(
            snapshot = PremiumStore.state.value,
            billing = PremiumBilling.state.value,
            message = null,
        ),
    )

    fun onEvent(event: PremiumEvent) {
        when (event) {
            PremiumEvent.StartTrial -> startTrial()

            is PremiumEvent.Subscribe -> {
                localMessage.value = null
                PremiumBilling.launchPurchase(event.activity)
            }

            PremiumEvent.RestorePurchases -> {
                localMessage.value = null
                PremiumBilling.restorePurchases()
            }

            PremiumEvent.DismissMessage -> localMessage.value = null
        }
    }

    private fun startTrial() {
        val started = PremiumStore.startTrial()
        localMessage.value = if (started) {
            "Masa coba gratis 7 hari dimulai. Semua fitur Premium terbuka untukmu."
        } else {
            "Masa coba gratis sudah pernah dipakai. Kamu tetap bisa berlangganan Premium."
        }
    }

    private companion object {
        fun toUiState(
            snapshot: PremiumSnapshot,
            billing: BillingUiState,
            message: String?,
        ): PremiumUiState {
            val now = System.currentTimeMillis()
            return PremiumUiState(
                tier = PremiumRules.tier(snapshot, now),
                trialStarted = snapshot.trialStartedAt > 0L,
                trialDaysLeft = PremiumRules.trialDaysLeft(snapshot, now),
                trialEnded = PremiumRules.trialEnded(snapshot, now),
                billing = billing,
                message = message,
            )
        }
    }
}
