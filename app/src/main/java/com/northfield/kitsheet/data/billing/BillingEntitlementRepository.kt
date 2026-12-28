package com.northfield.kitsheet.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryProductDetailsResult
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.kitsheet.data.local.KitSheetPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object KitSheetSkus {
    const val PRO_MONTHLY = "kitsheet_pro_monthly"
    const val PRO_YEARLY = "kitsheet_pro_yearly"
    const val PRO_LIFETIME = "kitsheet_pro_lifetime"

    val SUBS_SKUS = listOf(PRO_MONTHLY, PRO_YEARLY)
    val INAPP_SKUS = listOf(PRO_LIFETIME)
}

data class BillingPlanOffer(
    val productId: String,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
    val isAvailableInStore: Boolean = false,
)

sealed interface BillingUiStatus {
    data object Idle : BillingUiStatus
    data object Connecting : BillingUiStatus
    data object PurchasePending : BillingUiStatus
    data object PurchaseRestored : BillingUiStatus
    data object PurchaseActive : BillingUiStatus
    data class Error(val message: String) : BillingUiStatus
}

class BillingEntitlementRepository(
    context: Context,
    private val preferences: KitSheetPreferences,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _status = MutableStateFlow<BillingUiStatus>(BillingUiStatus.Idle)
    val status: StateFlow<BillingUiStatus> = _status.asStateFlow()

    private val _offers = MutableStateFlow(defaultOffers())
    val offers: StateFlow<List<BillingPlanOffer>> = _offers.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch {
                    handlePurchases(purchases.orEmpty(), isRestore = false)
                }
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _status.value = BillingUiStatus.Idle
            }

            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch { refreshPurchases(isRestore = true) }
            }

            else -> {
                _status.value = BillingUiStatus.Error(
                    result.debugMessage.ifBlank { "Google Play Billing unavailable" },
                )
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            scope.launch {
                queryCatalog()
                refreshPurchases(isRestore = false)
            }
            return
        }
        _status.value = BillingUiStatus.Connecting
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        scope.launch {
                            queryCatalog()
                            refreshPurchases(isRestore = false)
                        }
                    } else {
                        _status.value = BillingUiStatus.Idle
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _status.value = BillingUiStatus.Idle
                }
            },
        )
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            connectAndRefresh()
            return
        }
        scope.launch {
            refreshPurchases(isRestore = true)
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsById[productId]
        if (details == null || !billingClient.isReady) {
            _status.value = BillingUiStatus.Error(
                "Play Store product catalog not ready on this device. Use QA Pro Preview below for offline testing.",
            )
            return
        }
        val offerToken = if (productId in KitSheetSkus.SUBS_SKUS) {
            details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken
        }
        if (offerToken.isNullOrBlank()) {
            _status.value = BillingUiStatus.Error("No eligible Play offer found for $productId")
            return
        }
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offerToken)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _status.value = BillingUiStatus.Error(launchResult.debugMessage)
        }
    }

    private suspend fun queryCatalog() {
        val subsList = KitSheetSkus.SUBS_SKUS.map { sku ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(sku)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inappList = KitSheetSkus.INAPP_SKUS.map { sku ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(sku)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val subsResult = queryProductDetailsSuspending(
            QueryProductDetailsParams.newBuilder().setProductList(subsList).build(),
        )
        val inappResult = queryProductDetailsSuspending(
            QueryProductDetailsParams.newBuilder().setProductList(inappList).build(),
        )

        if (subsResult.first.responseCode == BillingClient.BillingResponseCode.OK) {
            subsResult.second?.productDetailsList.orEmpty().forEach { productDetailsById[it.productId] = it }
        }
        if (inappResult.first.responseCode == BillingClient.BillingResponseCode.OK) {
            inappResult.second?.productDetailsList.orEmpty().forEach { productDetailsById[it.productId] = it }
        }

        val updated = listOf(
            buildOffer(KitSheetSkus.PRO_MONTHLY, "$5.99/mo", isBestValue = false),
            buildOffer(KitSheetSkus.PRO_YEARLY, "$39.99/yr", isBestValue = true),
            buildOffer(KitSheetSkus.PRO_LIFETIME, "$69.99", isBestValue = false),
        )
        _offers.value = updated
    }

    private suspend fun queryProductDetailsSuspending(
        params: QueryProductDetailsParams,
    ): Pair<BillingResult, QueryProductDetailsResult?> = suspendCancellableCoroutine { cont ->
        billingClient.queryProductDetailsAsync(params) { result, detailsResult ->
            if (cont.isActive) {
                cont.resume(result to detailsResult)
            }
        }
    }

    private fun buildOffer(
        productId: String,
        fallbackPrice: String,
        isBestValue: Boolean,
    ): BillingPlanOffer {
        val details = productDetailsById[productId]
        val livePrice = if (productId in KitSheetSkus.SUBS_SKUS) {
            details?.subscriptionOfferDetails?.firstOrNull()
                ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
        } else {
            details?.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice
        }
        return BillingPlanOffer(
            productId = productId,
            formattedPrice = livePrice ?: fallbackPrice,
            isBestValue = isBestValue,
            isAvailableInStore = details != null,
        )
    }

    private suspend fun refreshPurchases(isRestore: Boolean) {
        val subsPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        )
        val inappPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
        )
        val combined = buildList {
            if (subsPurchases.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                addAll(subsPurchases.purchasesList)
            }
            if (inappPurchases.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                addAll(inappPurchases.purchasesList)
            }
        }
        handlePurchases(combined, isRestore = isRestore)
    }

    private suspend fun handlePurchases(purchases: List<Purchase>, isRestore: Boolean) {
        val allSkus = (KitSheetSkus.SUBS_SKUS + KitSheetSkus.INAPP_SKUS).toSet()
        val matching = purchases.filter { p -> p.products.any { it in allSkus } }

        val hasPurchased = matching.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val hasPending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        matching.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                billingClient.acknowledgePurchase(
                    AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build(),
                )
            }

        preferences.setPlayBillingPro(hasPurchased)

        _status.value = when {
            hasPurchased && isRestore -> BillingUiStatus.PurchaseRestored
            hasPurchased -> BillingUiStatus.PurchaseActive
            hasPending -> BillingUiStatus.PurchasePending
            isRestore -> BillingUiStatus.Error("No active KitSheet Pro purchases found on this Google account.")
            else -> BillingUiStatus.Idle
        }
    }

    private fun defaultOffers(): List<BillingPlanOffer> = listOf(
        BillingPlanOffer(KitSheetSkus.PRO_MONTHLY, "$5.99/mo", isBestValue = false),
        BillingPlanOffer(KitSheetSkus.PRO_YEARLY, "$39.99/yr", isBestValue = true),
        BillingPlanOffer(KitSheetSkus.PRO_LIFETIME, "$69.99", isBestValue = false),
    )
}
