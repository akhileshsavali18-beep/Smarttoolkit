package com.aistudio.smarttoolkit.tyvz.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.aistudio.smarttoolkit.tyvz.BuildConfig
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class BillingManager(private val context: Context) : PurchasesUpdatedListener {

    enum class SubscriptionPlan {
        MONTHLY,
        YEARLY
    }

    companion object {
        private const val TAG = "BillingManager"
        const val PRODUCT_PRO = "aps_tools_pro"

        // These are Google Play Console base-plan IDs.
        // Configure the same IDs in the subscription product.
        const val BASE_PLAN_MONTHLY = "monthly"
        const val BASE_PLAN_YEARLY = "yearly"

        @Volatile
        private var instance: BillingManager? = null

        fun getInstance(context: Context): BillingManager {
            return instance ?: synchronized(this) {
                instance ?: BillingManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // Play purchases and pre-existing server memberships are checked independently.
    private var legacy = Membership()
    private var reviewer = Membership()
    private var legacyKnown = false
    private var play = Membership()
    // Retain only the acknowledged, server-verified purchase for a plan switch.
    private var switchToken: String? = null
    private var playKnown = !PlayVerifier.configured
    private var playExpiry: kotlinx.coroutines.Job? = null
    private fun publish() {
        val current = when {
            play.active -> play
            legacy.active -> legacy
            reviewer.active -> reviewer
            play.state != MemberState.FREE -> play
            else -> legacy
        }
        _membership.value = current
        _isPremium.value = current.active
        _adsEligible.value = legacyKnown && playKnown && !current.active
    }

    private val _adsEligible = MutableStateFlow(false)
    val adsEligible: StateFlow<Boolean> = _adsEligible.asStateFlow()
    private val _membership = MutableStateFlow(Membership())
    internal val membership = _membership.asStateFlow()
    private var expiryTask: kotlinx.coroutines.Job? = null
    private val _isPremium = MutableStateFlow(false)
    private var entitlementListener: ListenerRegistration? = null
    private var authStateListener: AuthStateListener? = null
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _premiumProductDetails = MutableStateFlow<ProductDetails?>(null)
    val premiumProductDetails: StateFlow<ProductDetails?> = _premiumProductDetails.asStateFlow()

    private val _billingStatusMessage = MutableStateFlow<String?>(null)
    val billingStatusMessage: StateFlow<String?> = _billingStatusMessage.asStateFlow()

    private var billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    init {
        startServerEntitlementSync()
        if (!BuildConfig.DEBUG) {
            ReviewerAccess.start(context.applicationContext)
            scope.launch {
                ReviewerAccess.membership.collect {
                    reviewer = it
                    publish()
                }
            }
        }
    }

    /** Observe the server-owned subscriptions/{uid} record. Client writes are denied by Firestore rules. */
    fun startServerEntitlementSync() {
        if (authStateListener != null) return
        val auth = FirebaseAuth.getInstance()
        authStateListener = AuthStateListener { firebaseAuth ->
            expiryTask?.cancel()
            legacy = Membership()
            entitlementListener?.remove()
            entitlementListener = null
            legacyKnown = false
            publish()
            // Anonymous debug identities belong to PreviewReports, not legacy subscribers.
            // Keep the separate Google Play entitlement check in publish().
            val uid = firebaseAuth.currentUser?.takeUnless { BuildConfig.DEBUG && it.isAnonymous }?.uid
            if (uid == null) {
                legacyKnown = true
                publish()
                return@AuthStateListener
            }
            entitlementListener = FirebaseFirestore.getInstance()
                .collection("subscriptions")
                .document(uid)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
                    if (auth.currentUser?.uid != uid) return@addSnapshotListener
                    if (error != null) {
                        Log.w(TAG, "Unable to read server subscription entitlement", error)
                        legacyKnown = false
                        publish()
                        return@addSnapshotListener
                    }
                    if (snapshot == null) {
                        legacyKnown = false
                        publish()
                        return@addSnapshotListener
                    }
                    // Reviewer-demo grants are handled only by the isolated reviewer session.
                    if (snapshot.get("source") == REVIEW_SOURCE) {
                        expiryTask?.cancel()
                        legacy = Membership()
                        legacyKnown = !snapshot.metadata.isFromCache && !snapshot.metadata.hasPendingWrites()
                        publish()
                        return@addSnapshotListener
                    }
                    val status = snapshot.getString("status")
                    val expiresAt = when (val expiry = snapshot.get("expiresAt")) {
                        is Number -> expiry.toLong()
                        is com.google.firebase.Timestamp -> expiry.toDate().time
                        else -> null
                    }
                    if (status == "active" && expiresAt == null) {
                        legacyKnown = false
                        publish()
                        return@addSnapshotListener
                    }
                    val confirmed = !snapshot.metadata.isFromCache && !snapshot.metadata.hasPendingWrites()
                    val remaining = (expiresAt ?: 0L) - System.currentTimeMillis()
                    val state = when {
                        status == "pending" -> MemberState.PENDING
                        status == "on_hold" -> MemberState.HOLD
                        status == "grace" && remaining > 0 -> MemberState.GRACE
                        status in setOf("active", "canceled") && remaining > 0 -> MemberState.ACTIVE
                        status == "expired" || (status in setOf("active", "canceled") && remaining <= 0) -> MemberState.EXPIRED
                        else -> MemberState.FREE
                    }
                    if (!confirmed && state != MemberState.ACTIVE && state != MemberState.GRACE) return@addSnapshotListener
                    val member = Membership(state, snapshot.getString("plan"), expiresAt,
                        if (status == "canceled") false else snapshot.getBoolean("autoRenewing"),
                        snapshot.getString("source"), snapshot.getString("formattedPrice"))
                    expiryTask?.cancel()
                    legacy = member

                    legacyKnown = confirmed
                    publish()
                    if (member.active) {
                        expiryTask = scope.launch(Dispatchers.Main.immediate) {
                            kotlinx.coroutines.delay(remaining)
                            if (legacy != member || auth.currentUser?.uid != uid) return@launch
                            legacy = member.copy(state = MemberState.EXPIRED)
                            legacyKnown = confirmed
                            publish()
                        }
                    }
                }
        }
        auth.addAuthStateListener(authStateListener!!)
    }

    private var connecting = false
    private var restoreRequested = false
    private var buying = false
    private var generation = 0
    private var retryCount = 0
    private fun retryCheck(id: Int) {
        if (retryCount >= 3) return
        val wait = listOf(5_000L, 30_000L, 120_000L)[retryCount++]
        scope.launch {
            kotlinx.coroutines.delay(wait)
            if (generation == id) refreshSubscriptionEntitlement()
        }
    }
    private val prefs = context.getSharedPreferences("aps_play_status", Context.MODE_PRIVATE)
    internal val celebration = MutableStateFlow<String?>(null)
    internal val plans = MutableStateFlow(PlayPrices())
    private fun message(text: String) {
        _billingStatusMessage.value = text
    }
    fun clearStatusMessage() { _billingStatusMessage.value = null }

    fun refreshSubscriptionEntitlement() {
        if (billingClient.isReady) {
            queryPurchases()
            queryProductDetails()
            return
        }
        if (connecting) return
        connecting = true
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingServiceDisconnected() { connecting = false }
            override fun onBillingSetupFinished(result: BillingResult) {
                connecting = false
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryPurchases()
                    queryProductDetails()
                } else if (restoreRequested) {
                    restoreRequested = false
                    message("Google Play is unavailable. Check your Play account and try again.")
                }
            }
        })
    }

    fun restore() {
        restoreRequested = true
        message("Checking purchases with Google Play…")
        refreshSubscriptionEntitlement()
    }

    private fun offer(details: ProductDetails, annual: Boolean) =
        details.subscriptionOfferDetails?.firstOrNull {
            it.basePlanId == (if (annual) BASE_PLAN_YEARLY else BASE_PLAN_MONTHLY) &&
                it.offerId == null && it.pricingPhases.pricingPhaseList.singleOrNull()?.let { phase ->
                    phase.billingPeriod == (if (annual) "P1Y" else "P1M") &&
                        phase.recurrenceMode == ProductDetails.RecurrenceMode.INFINITE_RECURRING &&
                        phase.priceAmountMicros > 0
                } == true
        }

    private fun queryProductDetails() {
        val spec = QueryProductDetailsParams.Product.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS).setProductId(PRODUCT_PRO).build()
        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(listOf(spec)).build()
        ) { result, data ->
            val details = data.productDetailsList.firstOrNull { it.productId == PRODUCT_PRO }
                ?.takeIf { result.responseCode == BillingClient.BillingResponseCode.OK }
            _premiumProductDetails.value = details
            val month = details?.let { offer(it, false) }?.pricingPhases?.pricingPhaseList?.singleOrNull()
            val year = details?.let { offer(it, true) }?.pricingPhases?.pricingPhaseList?.singleOrNull()
            plans.value = if (month != null && year != null && month.priceCurrencyCode == year.priceCurrencyCode)
                PlayPrices(month.formattedPrice, year.formattedPrice, month.priceAmountMicros,
                    year.priceAmountMicros, year.priceCurrencyCode, true)
            else PlayPrices()
        }
    }

    internal fun buy(activity: Activity, annual: Boolean, displayed: PlayPrices, replacing: Membership? = null) {
        if (BuildConfig.VERSION_NAME.contains("-internal.") && PlayVerifier.configured) {
            if (buying || activity.isFinishing || activity.isDestroyed) return
            android.app.AlertDialog.Builder(activity)
                .setTitle("Test purchase only")
                .setMessage("Use the registered license tester account. In Google Play, select a test card. If you see only real payment methods, close checkout to avoid a charge.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Open Google Play") { _, _ -> startCheckout(activity, annual, displayed, replacing) }
                .show()
            return
        }
        startCheckout(activity, annual, displayed, replacing)
    }

    private fun startCheckout(activity: Activity, annual: Boolean, displayed: PlayPrices, replacing: Membership?) {
        if (buying || activity.isFinishing || activity.isDestroyed) return
        if (!PlayVerifier.configured || BuildConfig.DEBUG) {
            message("Checkout is off in this build. No payment was taken.")
            return
        }
        val oldToken = switchToken
        val canProceed = if (replacing == null) !_isPremium.value else {
            play == replacing && play.state == MemberState.ACTIVE && play.renews == true &&
                (play.until ?: 0L) > System.currentTimeMillis() && !oldToken.isNullOrBlank() &&
                play.plan == (if (annual) BASE_PLAN_MONTHLY else BASE_PLAN_YEARLY)
        }
        if (!playKnown || !legacyKnown || !canProceed || play.state == MemberState.PENDING ||
            play.state == MemberState.HOLD || displayed != plans.value || !displayed.loaded) {
            message("Check your membership and current prices before subscribing.")
            refreshSubscriptionEntitlement()
            return
        }
        val details = _premiumProductDetails.value ?: return
        val choice = offer(details, annual) ?: return
        val item = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details).setOfferToken(choice.offerToken).build()
        val flow = BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(item))
        if (replacing != null) {
            flow.setSubscriptionUpdateParams(
                BillingFlowParams.SubscriptionUpdateParams.newBuilder()
                    .setOldPurchaseToken(requireNotNull(oldToken))
                    .setSubscriptionReplacementMode(BillingFlowParams.SubscriptionUpdateParams.ReplacementMode.WITHOUT_PRORATION)
                    .build()
            )
        }
        buying = true
        val result = billingClient.launchBillingFlow(activity, flow.build())
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            buying = false
            message("Google Play could not open checkout. Refreshing membership.")
            refreshSubscriptionEntitlement()
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        buying = false
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val owned = purchases?.filter { PRODUCT_PRO in it.products }.orEmpty()
                if (owned.isEmpty()) queryPurchases() else reconcile(owned, ++generation, true)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> message("Purchase cancelled.")
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> restore()
            else -> message("Purchase could not be confirmed. Use Restore Purchase to check.")
        }
    }

    private fun queryPurchases() {
        val id = ++generation
        billingClient.queryPurchasesAsync(QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS).build()) { result, purchases ->
            if (id != generation) return@queryPurchasesAsync
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                if (restoreRequested) message("Could not check Google Play. Try again.")
                restoreRequested = false
                return@queryPurchasesAsync
            }
            reconcile(purchases.filter { PRODUCT_PRO in it.products }, id, false)
        }
    }

    private fun reconcile(owned: List<Purchase>, id: Int, fromCheckout: Boolean) {
        val purchase = owned.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        switchToken = null
        if (purchase == null) {
            val pending = owned.any { it.purchaseState == Purchase.PurchaseState.PENDING }
            playExpiry?.cancel()
            play = when {
                pending -> Membership(MemberState.PENDING, provider = "Google Play")
                play.until?.let { it <= System.currentTimeMillis() } == true -> play.copy(state = MemberState.EXPIRED)
                else -> Membership()
            }
            playKnown = true
            publish()
            if (pending) message("Payment pending. PRO starts after confirmation.")
            else if (restoreRequested) message(if (legacy.active) "PRO is active." else "No current subscription found on this Play account.")
            restoreRequested = false
            return
        }
        playKnown = false
        publish()
        scope.launch {
            val verified = runCatching {
                withContext(Dispatchers.IO) { PlayVerifier.check(purchase.purchaseToken) }
            }.getOrNull()
            if (id != generation) return@launch
            val restoring = restoreRequested
            restoreRequested = false
            if (verified == null) {
                if (PlayVerifier.configured) retryCheck(id)
                if (restoring || fromCheckout) message("Could not verify your subscription. Please retry Restore Purchase.")
                return@launch
            }
            if (purchase.isAcknowledged) {
                retryCount = 0
                switchToken = purchase.purchaseToken
            }
            val priorPlan = play.plan
            play = verified
            playKnown = true
            publish()
            playExpiry?.cancel()
            val until = verified.until
            if (verified.active && until != null) {
                val previous = prefs.getLong("verified_until", 0L)
                prefs.edit().putLong("verified_until", until).apply()
                if (restoring) message("PRO restored successfully.")
                else if (priorPlan != null && priorPlan != verified.plan && fromCheckout)
                    message("Google Play confirmed your new PRO plan.")
                else if (previous != until && !purchase.isAcknowledged) {
                    celebration.value = if (previous == 0L) "first" else "back"
                } else if (previous > 0 && until > previous && verified.state == MemberState.ACTIVE)
                    message("PRO membership renewed.")
                if (!purchase.isAcknowledged) {
                    billingClient.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken).build()) { ack ->
                        if (ack.responseCode != BillingClient.BillingResponseCode.OK) {
                            message("Confirmation pending. Reopen APS Tools to retry.")
                            retryCheck(id)
                        } else if (generation == id && play == verified) {
                            switchToken = purchase.purchaseToken
                            retryCount = 0
                        }
                    }
                }
                playExpiry = scope.launch {
                    kotlinx.coroutines.delay((until - System.currentTimeMillis()).coerceAtLeast(1000L))
                    if (play == verified) {
                        switchToken = null
                        play = verified.copy(state = MemberState.EXPIRED)
                        playKnown = false
                        publish()
                        refreshSubscriptionEntitlement()
                    }
                }
            } else if (restoring || fromCheckout) message(verified.headline(System.currentTimeMillis()))
        }
    }
}
