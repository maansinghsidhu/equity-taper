package com.northfield.equitytaper.data.billing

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
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.equitytaper.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

enum class ProPlanId(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    MONTHLY("equitytaper_pro_monthly", BillingClient.ProductType.SUBS, "$3.99 / mo"),
    YEARLY("equitytaper_pro_yearly", BillingClient.ProductType.SUBS, "$24.99 / yr"),
    LIFETIME("equitytaper_pro_lifetime", BillingClient.ProductType.INAPP, "$49.99 once"),
}

data class ProCatalogItem(
    val plan: ProPlanId,
    val formattedPrice: String,
    val isLiveFromPlay: Boolean,
)

data class BillingUiState(
    val activeTier: AppTier = AppTier.FREE,
    val isPlayConnected: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isDebugPreviewEnabled: Boolean = false,
    val statusMessage: String? = null,
    val catalog: List<ProCatalogItem> = ProPlanId.entries.map {
        ProCatalogItem(plan = it, formattedPrice = it.fallbackPrice, isLiveFromPlay = false)
    },
)

interface EntitlementRepository {
    val state: StateFlow<BillingUiState>
    fun refreshPurchases()
    fun launchPurchase(activity: Activity, plan: ProPlanId)
    fun restorePurchases()
    suspend fun setDebugProPreview(enabled: Boolean)
    fun clearStatusMessage()
}

class PlayBillingEntitlementRepository(
    context: Context,
    private val prefs: UserPreferencesRepository,
) : EntitlementRepository, PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val hasPlayEntitlement = MutableStateFlow(false)
    private val isConnected = MutableStateFlow(false)
    private val isPending = MutableStateFlow(false)
    private val statusMsg = MutableStateFlow<String?>(null)
    private val productDetailsMap = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())

    override val state: StateFlow<BillingUiState> = combine(
        hasPlayEntitlement,
        prefs.preferencesFlow,
        isConnected,
        isPending,
        productDetailsMap,
    ) { playEntitled, prefState, connected, pending, details ->
        val effectiveTier = if (playEntitled || prefState.debugProPreview) AppTier.PRO else AppTier.FREE
        val catalog = ProPlanId.entries.map { plan ->
            val pd = details[plan.productId]
            val price = resolveFormattedPrice(plan, pd)
            ProCatalogItem(
                plan = plan,
                formattedPrice = price,
                isLiveFromPlay = pd != null,
            )
        }
        BillingUiState(
            activeTier = effectiveTier,
            isPlayConnected = connected,
            isPendingPurchase = pending,
            isDebugPreviewEnabled = prefState.debugProPreview,
            statusMessage = statusMsg.value,
            catalog = catalog,
        )
    }.combine(statusMsg) { billingState, msg ->
        billingState.copy(statusMessage = msg)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = BillingUiState(),
    )

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    init {
        connectIfNeeded()
    }

    override fun refreshPurchases() {
        if (!billingClient.isReady) {
            connectIfNeeded()
        } else {
            queryActivePurchases()
        }
    }

    override fun restorePurchases() {
        statusMsg.value = "Checking Google Play purchase history..."
        refreshPurchases()
    }

    override fun launchPurchase(activity: Activity, plan: ProPlanId) {
        val details = productDetailsMap.value[plan.productId]
        if (!billingClient.isReady || details == null) {
            statusMsg.value = "Google Play Billing unavailable offline. Use Pro Preview in Settings to test."
            connectIfNeeded()
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (plan.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                statusMsg.value = "Subscription offer not yet published on Play Console."
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            statusMsg.value = "Purchase flow error (${result.responseCode}): ${result.debugMessage}"
        }
    }

    override suspend fun setDebugProPreview(enabled: Boolean) {
        prefs.setDebugProPreview(enabled)
        statusMsg.value = if (enabled) {
            "Test/Preview Pro Mode enabled locally."
        } else {
            "Test/Preview Pro Mode disabled."
        }
    }

    override fun clearStatusMessage() {
        statusMsg.value = null
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> handlePurchases(purchases.orEmpty())
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                statusMsg.value = "Purchase canceled."
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryActivePurchases()
            }
            else -> {
                statusMsg.value = "Billing status (${result.responseCode}): ${result.debugMessage}"
            }
        }
    }

    private fun connectIfNeeded() {
        if (billingClient.isReady) return
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        isConnected.value = true
                        queryCatalog()
                        queryActivePurchases()
                    } else {
                        isConnected.value = false
                    }
                }

                override fun onBillingServiceDisconnected() {
                    isConnected.value = false
                }
            },
        )
    }

    private fun queryCatalog() {
        queryCatalogForType(
            ProPlanId.entries.filter { it.productType == BillingClient.ProductType.SUBS },
            BillingClient.ProductType.SUBS,
        )
        queryCatalogForType(
            ProPlanId.entries.filter { it.productType == BillingClient.ProductType.INAPP },
            BillingClient.ProductType.INAPP,
        )
    }

    private fun queryCatalogForType(plans: List<ProPlanId>, productType: String) {
        val products = plans.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.productId)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updated = productDetailsMap.value.toMutableMap()
                for (item in queryResult.productDetailsList) {
                    updated[item.productId] = item
                }
                productDetailsMap.value = updated
            }
        }
    }

    private fun queryActivePurchases() {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subResult, subPurchases ->
            val validSubs = if (subResult.responseCode == BillingClient.BillingResponseCode.OK) {
                subPurchases
            } else {
                emptyList()
            }
            billingClient.queryPurchasesAsync(inappParams) { inappResult, inappPurchases ->
                val validInapp = if (inappResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inappPurchases
                } else {
                    emptyList()
                }
                handlePurchases(validSubs + validInapp)
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var entitled = false
        var pendingFound = false
        for (purchase in purchases) {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (purchase.products.any { prod -> ProPlanId.entries.any { it.productId == prod } }) {
                        entitled = true
                    }
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingFound = true
                }
            }
        }
        val wasEntitled = hasPlayEntitlement.value
        hasPlayEntitlement.value = entitled
        isPending.value = pendingFound
        if (pendingFound && !entitled) {
            statusMsg.value = "Purchase pending confirmation from Google Play."
        } else if (entitled && !wasEntitled) {
            statusMsg.value = "EquityTaper Pro active via Google Play."
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { result ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                scope.launch {
                    statusMsg.value = "Acknowledging purchase pending (${result.responseCode})."
                }
            }
        }
    }

    private fun resolveFormattedPrice(plan: ProPlanId, details: ProductDetails?): String {
        if (details == null) return plan.fallbackPrice
        return if (plan.productType == BillingClient.ProductType.SUBS) {
            details.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
                ?: plan.fallbackPrice
        } else {
            details.oneTimePurchaseOfferDetails?.formattedPrice ?: plan.fallbackPrice
        }
    }
}
