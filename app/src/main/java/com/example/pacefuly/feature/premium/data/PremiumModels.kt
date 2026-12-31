package com.example.pacefuly.feature.premium.data

import kotlinx.serialization.Serializable

/** Paket pengguna: Free, sedang masa coba 7 hari, atau Premium berbayar. */
enum class PremiumTier {
    Free,
    Trial,
    Premium,
}

/** Status paket dan pemakaian kuota harian yang tersimpan lokal. */
@Serializable
data class PremiumSnapshot(
    val subscribed: Boolean = false,
    val trialStartedAt: Long = 0L,
    val usageDay: Long = 0L,
    val dailyAiActions: Int = 0,
    val dailyCompanionMessages: Int = 0,
    val avatarGenerations: Int = 0,
)

/** Status koneksi Play Billing dan produk langganan. */
data class BillingUiState(
    val connected: Boolean = false,
    val productReady: Boolean = false,
    val price: String? = null,
    val purchaseInProgress: Boolean = false,
    val statusMessage: String? = null,
)
