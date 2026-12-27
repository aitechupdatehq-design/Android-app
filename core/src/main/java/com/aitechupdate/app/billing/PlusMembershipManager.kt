package com.aitechupdate.app.billing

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
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Product IDs and shared copy for AI Tech Update Plus, matching the iOS / tvOS
 * StoreKit 2 product IDs 1:1 so subscriptions stay aligned across Apple and Google Play.
 */
object PlusProducts {
    const val MONTHLY_PRODUCT_ID = "com.aitechupdate.app.plus.monthly"
    const val ANNUAL_PRODUCT_ID = "com.aitechupdate.app.plus.annual"

    val ALL_PRODUCT_IDS: List<String> = listOf(MONTHLY_PRODUCT_ID, ANNUAL_PRODUCT_ID)
    val SUPPORTER_PRODUCT_IDS: Set<String> = setOf(MONTHLY_PRODUCT_ID, ANNUAL_PRODUCT_ID)

    const val TITLE = "AI Tech Update Plus"
    const val INTRO =
        "The channel is free for everyone, and it stays that way. Plus is for viewers who want to back the channel directly — and get more from the app while they're at it. No sponsors, no ads dressed as news: Plus is how this channel stays independent."
    const val ANNUAL_SAVINGS_NOTE =
        "Yearly works out to about four months on us next to paying monthly."

    /**
     * Approved Plus benefits tailored honestly for Android (Phone, Wear OS, and Android TV).
     */
    val BENEFITS: List<String> = listOf(
        "Direct channel support — back independent, ad-free Apple, AI, and smart home coverage.",
        "Listen to every narrated story — Read Aloud audio in the channel's own voice when narration is published.",
        "The full archive — browse and search every story in the feed across phone, watch, and TV.",
        "Offline reading — keep the latest stories cached and saved on your device with no connection.",
        "The Supporter badge — shown in the app across your Android devices, with our thanks."
    )

    fun renewalDisclosure(showTrialCopy: Boolean): String = if (showTrialCopy) {
        "The free trial is for new subscribers. After the trial, and on the yearly plan, the subscription auto-renews at the price shown until cancelled. Cancel anytime in your Google Play subscription settings. Payment is charged to your Google Play account."
    } else {
        "The subscription auto-renews at the price shown until cancelled. Cancel anytime in your Google Play subscription settings. Payment is charged to your Google Play account."
    }
}

data class PlusPlan(
    val productId: String,
    val formattedPrice: String,
    val hasFreeTrial: Boolean,
    val offerToken: String,
    internal val productDetails: ProductDetails
)

data class PlusUiState(
    val monthlyPlan: PlusPlan? = null,
    val annualPlan: PlusPlan? = null,
    val isSupporter: Boolean = false,
    val isWorking: Boolean = false,
    val isLoadingProducts: Boolean = true,
    val message: String? = null
) {
    val hasAnyPlan: Boolean get() = monthlyPlan != null || annualPlan != null
    val hasMonthlyFreeTrial: Boolean get() = monthlyPlan?.hasFreeTrial == true
}

/**
 * Shared Google Play Billing Library 9.2.1 membership manager for Phone, Wear OS, and Android TV.
 *
 * Mirrors iOS `MembershipStore.swift`:
 *  - Loads monthly (`com.aitechupdate.app.plus.monthly`) and annual (`com.aitechupdate.app.plus.annual`) subscriptions.
 *  - Queries active Google Play entitlements on launch, resume, and restore (never relies on a stale local flag).
 *  - Acknowledges unacknowledged purchases via BillingClient so Google Play never auto-refunds after 3 days.
 *  - Uses `enableAutoServiceReconnection()` from Billing Library 8+/9+ for resilient service reconnection.
 */
class PlusMembershipManager(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlusUiState())
    val state: StateFlow<PlusUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    init {
        connectAndRefresh()
    }

    fun refresh() {
        if (billingClient.isReady) {
            scope.launch {
                loadProductsInternal()
                refreshEntitlementInternal(userInitiatedRestore = false)
            }
        } else {
            connectAndRefresh()
        }
    }

    fun restore() {
        _state.update { it.copy(isWorking = true, message = null) }
        if (billingClient.isReady) {
            scope.launch {
                loadProductsInternal()
                refreshEntitlementInternal(userInitiatedRestore = true)
                _state.update { it.copy(isWorking = false) }
            }
        } else {
            connectAndRefresh(userInitiatedRestore = true)
        }
    }

    fun purchase(activity: Activity, plan: PlusPlan) {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(message = "Google Play Billing is still connecting. Please try again in a moment.")
            }
            connectAndRefresh()
            return
        }
        _state.update { it.copy(isWorking = true, message = null) }
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(plan.productDetails)
            .setOfferToken(plan.offerToken)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isWorking = false,
                    message = if (result.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
                        null
                    } else {
                        "The purchase couldn't start right now. Nothing was charged — you can try again."
                    }
                )
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    fun destroy() {
        scope.cancel()
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        scope.launch {
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    val list = purchases.orEmpty()
                    if (list.isEmpty()) {
                        refreshEntitlementInternal(userInitiatedRestore = false)
                    } else {
                        handlePurchases(list)
                    }
                }
                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    _state.update { it.copy(isWorking = false) }
                }
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                    refreshEntitlementInternal(userInitiatedRestore = false)
                    _state.update {
                        it.copy(
                            isWorking = false,
                            message = "Your membership is already active — thank you."
                        )
                    }
                }
                else -> {
                    _state.update {
                        it.copy(
                            isWorking = false,
                            message = "The purchase didn't go through. Nothing was charged — you can try again."
                        )
                    }
                }
            }
        }
    }

    private fun connectAndRefresh(userInitiatedRestore: Boolean = false) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                scope.launch {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        loadProductsInternal()
                        refreshEntitlementInternal(userInitiatedRestore = userInitiatedRestore)
                    } else {
                        _state.update {
                            it.copy(
                                isLoadingProducts = false,
                                isWorking = false,
                                message = if (userInitiatedRestore) {
                                    "Couldn't reach Google Play right now. Please try again later."
                                } else {
                                    it.message
                                }
                            )
                        }
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                // Billing Library 8+/9+ auto-reconnects via enableAutoServiceReconnection().
            }
        })
    }

    private suspend fun loadProductsInternal() {
        val products = PlusProducts.ALL_PRODUCT_IDS.map { productId ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(params)
        }
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update { it.copy(isLoadingProducts = false) }
            return
        }

        val detailsList = result.productDetailsList.orEmpty()
        val monthly = detailsList
            .firstOrNull { it.productId == PlusProducts.MONTHLY_PRODUCT_ID }
            ?.toPlusPlan()
        val annual = detailsList
            .firstOrNull { it.productId == PlusProducts.ANNUAL_PRODUCT_ID }
            ?.toPlusPlan()

        _state.update {
            it.copy(
                monthlyPlan = monthly,
                annualPlan = annual,
                isLoadingProducts = false
            )
        }
    }

    private suspend fun refreshEntitlementInternal(userInitiatedRestore: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val result = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(params)
        }
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            if (userInitiatedRestore) {
                _state.update {
                    it.copy(
                        isWorking = false,
                        message = "Couldn't check Google Play right now. Please try again."
                    )
                }
            }
            return
        }

        var active = false
        for (purchase in result.purchasesList) {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                purchase.products.any { it in PlusProducts.SUPPORTER_PRODUCT_IDS }
            ) {
                acknowledgeIfNeeded(purchase)
                active = true
            }
        }
        _state.update { current ->
            current.copy(
                isSupporter = active,
                isWorking = false,
                message = if (userInitiatedRestore) {
                    if (active) {
                        "Your membership is active — thank you."
                    } else {
                        "No active membership was found for your Google Play account."
                    }
                } else {
                    current.message
                }
            )
        }
    }

    private suspend fun handlePurchases(purchases: List<Purchase>) {
        var granted = false
        var pending = false
        for (purchase in purchases) {
            if (purchase.products.none { it in PlusProducts.SUPPORTER_PRODUCT_IDS }) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    val ackOk = acknowledgeIfNeeded(purchase)
                    if (ackOk) {
                        granted = true
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
                else -> Unit
            }
        }
        if (granted) {
            _state.update {
                it.copy(
                    isSupporter = true,
                    isWorking = false,
                    message = "Thank you — you're now a supporter."
                )
            }
        } else if (pending) {
            _state.update {
                it.copy(
                    isWorking = false,
                    message = "Your purchase is pending approval. It will activate here once Google Play confirms it."
                )
            }
        } else {
            refreshEntitlementInternal(userInitiatedRestore = false)
        }
    }

    private suspend fun acknowledgeIfNeeded(purchase: Purchase): Boolean {
        if (purchase.isAcknowledged) return true
        val ackParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        val result = withContext(Dispatchers.IO) {
            billingClient.acknowledgePurchase(ackParams)
        }
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    private fun ProductDetails.toPlusPlan(): PlusPlan? {
        val offers = subscriptionOfferDetails.orEmpty()
        if (offers.isEmpty()) return null

        // Prefer an eligible free-trial introductory offer if present, otherwise use the base plan.
        val trialOffer = offers.firstOrNull { offer ->
            offer.pricingPhases.pricingPhaseList.any { it.priceAmountMicros == 0L }
        }
        val selectedOffer = trialOffer ?: offers.first()
        val phases = selectedOffer.pricingPhases.pricingPhaseList
        val recurringPaidPhase = phases.firstOrNull { it.priceAmountMicros > 0L }
            ?: phases.lastOrNull()
            ?: return null

        return PlusPlan(
            productId = productId,
            formattedPrice = recurringPaidPhase.formattedPrice,
            hasFreeTrial = trialOffer != null,
            offerToken = selectedOffer.offerToken,
            productDetails = this
        )
    }
}
