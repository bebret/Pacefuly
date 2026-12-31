package com.example.pacefuly.feature.premium.data

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Pembungkus Google Play Billing untuk langganan Premium. Pembelian dan
 * pemulihan diproses Play Store; status kepemilikan disimpan ke PremiumStore.
 * Jika Play Store tidak tersedia (mis. perangkat tanpa layanan Google Play),
 * langganan tidak bisa dibeli tetapi masa coba gratis tetap berjalan.
 */
object PremiumBilling {

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private var client: BillingClient? = null
    private var details: ProductDetails? = null
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val billingClient = BillingClient.newBuilder(context.applicationContext)
            .setListener(
                PurchasesUpdatedListener { result, purchases ->
                    onPurchasesUpdated(result, purchases)
                },
            )
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build(),
            )
            .build()
        client = billingClient

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingResponseCode.OK) {
                    _state.update { it.copy(connected = true, statusMessage = null) }
                    queryProductDetails()
                    syncPurchases(announce = false)
                } else {
                    _state.update {
                        it.copy(
                            connected = false,
                            statusMessage = "Play Store tidak tersedia di perangkat ini. Coba gratis 7 hari tetap bisa dipakai.",
                        )
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                _state.update { it.copy(connected = false) }
            }
        })
    }

    fun launchPurchase(activity: Activity) {
        val billingClient = client
        val product = details
        if (billingClient == null || product == null) {
            _state.update {
                it.copy(
                    statusMessage = "Langganan belum bisa dibeli karena Play Store belum tersedia. Coba gratis 7 hari tetap bisa dipakai.",
                )
            }
            return
        }

        val offerToken = product.subscriptionOfferDetails?.firstOrNull()?.offerToken
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(product)
            .apply {
                if (offerToken != null) setOfferToken(offerToken)
            }
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        _state.update { it.copy(purchaseInProgress = true, statusMessage = null) }
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    purchaseInProgress = false,
                    statusMessage = purchaseErrorMessage(result.responseCode),
                )
            }
        }
    }

    fun restorePurchases() {
        syncPurchases(announce = true)
    }

    private fun queryProductDetails() {
        val billingClient = client ?: return
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PremiumRules.PREMIUM_PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode != BillingResponseCode.OK) {
                _state.update {
                    it.copy(
                        productReady = false,
                        statusMessage = "Detail langganan belum bisa dimuat dari Play Store.",
                    )
                }
                return@queryProductDetailsAsync
            }

            val product = queryResult.productDetailsList
                .firstOrNull { it.productId == PremiumRules.PREMIUM_PRODUCT_ID }
            details = product
            val price = product?.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.lastOrNull()
                ?.formattedPrice
            _state.update {
                it.copy(
                    productReady = product != null,
                    price = price,
                    statusMessage = if (product == null) {
                        "Produk langganan belum tersedia di Play Store."
                    } else {
                        it.statusMessage
                    },
                )
            }
        }
    }

    private fun syncPurchases(announce: Boolean) {
        val billingClient = client ?: return
        if (!billingClient.isReady) {
            if (announce) {
                _state.update { it.copy(statusMessage = "Play Store belum tersambung. Coba lagi nanti, ya.") }
            }
            return
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode != BillingResponseCode.OK) {
                if (announce) {
                    _state.update { it.copy(statusMessage = "Tidak bisa memeriksa pembelian Play Store.") }
                }
                return@queryPurchasesAsync
            }

            val active = purchases.filter { it.isActivePremiumPurchase() }
            PremiumStore.setSubscribed(active.isNotEmpty())
            active.filter { !it.isAcknowledged }.forEach { acknowledge(it) }

            if (announce) {
                _state.update {
                    it.copy(
                        statusMessage = if (active.isNotEmpty()) {
                            "Langganan Premium dipulihkan."
                        } else {
                            "Belum ada langganan aktif di akun ini."
                        },
                    )
                }
            }
        }
    }

    private fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingResponseCode.OK -> {
                val active = purchases.orEmpty().filter { it.isActivePremiumPurchase() }
                if (active.isNotEmpty()) {
                    PremiumStore.setSubscribed(true)
                    active.filter { !it.isAcknowledged }.forEach { acknowledge(it) }
                    _state.update {
                        it.copy(
                            purchaseInProgress = false,
                            statusMessage = "Premium aktif. Terima kasih!",
                        )
                    }
                } else if (!purchases.isNullOrEmpty()) {
                    _state.update {
                        it.copy(
                            purchaseInProgress = false,
                            statusMessage = "Pembayaran sedang diproses Play Store. Premium aktif setelah selesai.",
                        )
                    }
                } else {
                    _state.update { it.copy(purchaseInProgress = false) }
                }
            }

            BillingResponseCode.USER_CANCELED -> _state.update {
                it.copy(
                    purchaseInProgress = false,
                    statusMessage = "Pembelian dibatalkan. Tidak ada tagihan.",
                )
            }

            else -> _state.update {
                it.copy(
                    purchaseInProgress = false,
                    statusMessage = purchaseErrorMessage(result.responseCode),
                )
            }
        }
    }

    private fun acknowledge(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client?.acknowledgePurchase(params) { result ->
            if (result.responseCode != BillingResponseCode.OK) {
                _state.update {
                    it.copy(
                        statusMessage = "Premium tersimpan, tapi konfirmasi ke Play Store tertunda.",
                    )
                }
            }
        }
    }

    private fun Purchase.isActivePremiumPurchase(): Boolean =
        purchaseState == Purchase.PurchaseState.PURCHASED &&
            products.contains(PremiumRules.PREMIUM_PRODUCT_ID)

    private fun purchaseErrorMessage(code: Int): String = when (code) {
        BillingResponseCode.USER_CANCELED ->
            "Pembelian dibatalkan. Tidak ada tagihan."

        BillingResponseCode.ITEM_ALREADY_OWNED ->
            "Langganan Premium sudah aktif di akun ini."

        BillingResponseCode.BILLING_UNAVAILABLE,
        BillingResponseCode.SERVICE_UNAVAILABLE,
        -> "Play Store belum tersedia di perangkat ini."

        else -> "Pembayaran gagal. Coba lagi, ya."
    }
}
