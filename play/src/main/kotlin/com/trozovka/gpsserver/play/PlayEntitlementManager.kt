package com.trozovka.gpsserver.play

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.trozovka.gpsserver.core.entitlement.EntitlementManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** Pro is one Google Play purchase, owned for good. Free sessions last [FREE_SESSION_MILLIS]. */
class PlayEntitlementManager(context: Context) : EntitlementManager {
    private val app = context.applicationContext
    private val store = ProStore(app)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val connectLock = Mutex()

    private val _pro = MutableStateFlow(store.pro)
    val pro: StateFlow<Boolean> = _pro.asStateFlow()

    private val billing = BillingClient.newBuilder(app)
        .setListener { result, _ ->
            if (result.responseCode == BillingResponseCode.OK ||
                result.responseCode == BillingResponseCode.ITEM_ALREADY_OWNED
            ) {
                scope.launch { refresh() }
            }
        }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    init {
        scope.launch { refresh() }
    }

    override val tierName: String
        get() = if (_pro.value) "Pro" else "Free"

    override suspend fun maxRuntimeMillis(): Long? {
        // Play may not answer (offline, service stuck): then the remembered state decides.
        withTimeoutOrNull(PLAY_TIMEOUT_MILLIS) { refresh() }
        return if (_pro.value) null else FREE_SESSION_MILLIS
    }

    override val capExpiredMessage: String
        get() = "Free sessions last 2 hours. Press Start to run another one, or get Pro in Settings for no time limit."

    @Composable
    override fun SettingsExtras() = ProSection(this)

    /** Asks Google Play what is owned, acknowledges new purchases and remembers the answer. */
    suspend fun refresh() {
        val pro = ProStatus.update(store.pro, owned(), isOnline())
        store.pro = pro
        _pro.value = pro
    }

    private suspend fun owned(): Boolean? {
        if (!connect()) return null
        val query = QueryPurchasesParams.newBuilder().setProductType(ProductType.INAPP).build()
        val result = billing.queryPurchasesAsync(query)
        if (result.billingResult.responseCode != BillingResponseCode.OK) return null
        val purchase = result.purchasesList.find {
            PRODUCT_ID in it.products && it.purchaseState == Purchase.PurchaseState.PURCHASED
        } ?: return false
        // Google refunds purchases that are not acknowledged within 3 days.
        if (!purchase.isAcknowledged) {
            billing.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build(),
            )
        }
        return true
    }

    private suspend fun connect(): Boolean = connectLock.withLock {
        if (billing.isReady) return true
        val done = CompletableDeferred<Boolean>()
        billing.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                done.complete(result.responseCode == BillingResponseCode.OK)
            }

            override fun onBillingServiceDisconnected() {
                done.complete(false)
            }
        })
        return withTimeoutOrNull(PLAY_TIMEOUT_MILLIS) { done.await() } ?: false
    }

    /** The product with its price, or null when Google Play cannot be reached. */
    suspend fun product(): ProductDetails? {
        if (!connect()) return null
        return billing.queryProductDetails(
            QueryProductDetailsParams.newBuilder().setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_ID)
                        .setProductType(ProductType.INAPP)
                        .build(),
                ),
            ).build(),
        ).productDetailsList?.firstOrNull()
    }

    /** Opens Google's purchase sheet; the result arrives through the listener above. */
    fun buy(activity: Activity, product: ProductDetails): Boolean {
        val item = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(product).build()
        val params = BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(item)).build()
        return billing.launchBillingFlow(activity, params).responseCode == BillingResponseCode.OK
    }

    private fun isOnline(): Boolean {
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    companion object {
        /** Must match the one-time product created in Play Console exactly. */
        const val PRODUCT_ID = "pro_unlock"
        const val FREE_SESSION_MILLIS = 2L * 60 * 60 * 1000
        private const val PLAY_TIMEOUT_MILLIS = 5_000L
    }
}
