package com.aistudio.smarttoolkit.tyvz.ads

import com.aistudio.smarttoolkit.tyvz.config.RemoteSettings
import android.app.Activity
import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aistudio.smarttoolkit.tyvz.BuildConfig
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import com.aistudio.smarttoolkit.tyvz.analytics.PreviewReports
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges

// AdConfig uses the same build type as the manifest's AdMob application ID.
object AdManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var initializing = false
    internal var ready by mutableStateOf(false)
        private set
    internal var status by mutableStateOf("Waiting for privacy check…")
        private set
    internal var bannerStatus by mutableStateOf("Waiting")
    internal var busy by mutableStateOf(false)
        private set
    private var interstitial: InterstitialAd? = null
    private var loadedAt = 0L
    private var lastShown: Long? = null
    internal var previewOffer by mutableStateOf(false)
    internal fun cooldownSeconds(): Long {
        val elapsed = SystemClock.elapsedRealtime() - (lastShown ?: return 0L)
        return ((60_000L - elapsed).coerceAtLeast(0L) + 999L) / 1000L
    }
    internal var loading by mutableStateOf(false)
        private set
    internal var available by mutableStateOf(false)
        private set

    internal data class Controls(
        val banner: Boolean = true,
        val interstitial: Boolean = true,
        val rewarded: Boolean = true,
        val source: String = "Remote Config only"
    )
    internal var controls by mutableStateOf(Controls())
        private set
    private var watching = false
    private var registration: ListenerRegistration? = null
    private var revision = 0

    private fun watchPreview(app: Context) {
        if (!BuildConfig.DEBUG || watching) return
        watching = true
        scope.launch {
            PreviewReports.uid.collect { id ->
                val current = ++revision
                registration?.remove()
                registration = null
                if (id.isEmpty()) {
                    controls = Controls()
                    preload(app)
                    return@collect
                }
                controls = Controls(false, false, false, "Checking admin settings…")
                registration = FirebaseFirestore.getInstance("default")
                    .collection("preview_controls").document("ads")
                    .addSnapshotListener(MetadataChanges.INCLUDE) { doc, error ->
                        if (current != revision || id != PreviewReports.uid.value) return@addSnapshotListener
                        controls = when {
                            error != null || doc == null -> Controls(false,false,false,"Unavailable · restart to retry")
                            doc.metadata.isFromCache && !doc.exists() -> Controls(false,false,false,"Waiting for server")
                            !doc.exists() -> Controls()
                            else -> Controls(doc.getBoolean("banner") == true,
                                doc.getBoolean("interstitial") == true,
                                doc.getBoolean("rewarded") == true,
                                if (doc.metadata.isFromCache) "Saved admin settings" else "Admin settings synced")
                        }
                        if (!controls.interstitial) {
                            interstitial = null
                            available = false
                        } else preload(app)
                    }
            }
        }
    }

    private fun allowed(context: Context) =
        ConsentManager.canRequestAdsNow() &&
        BillingManager.getInstance(context.applicationContext).adsEligible.value &&
        !BillingManager.getInstance(context.applicationContext).isPremium.value

    private fun canShow(activity: Activity) = !activity.isFinishing && !activity.isDestroyed &&
        activity.hasWindowFocus() && RemoteSettings.state.value.fullScreenAds && allowed(activity)

    fun initialize(context: Context) {
        if (BuildConfig.DEBUG) watchPreview(context.applicationContext)
        if (!allowed(context) || initializing || ready) return
        initializing = true
        status = "Starting Google Mobile Ads…"
        val app = context.applicationContext
        scope.launch(Dispatchers.IO) {
            try {
                MobileAds.initialize(app) {
                    scope.launch {
                        initializing = false
                        ready = true
                        status = if (BuildConfig.DEBUG) "Test mode ready" else "Ready"
                        preload(app)
                    }
                }
            } catch (e: Exception) {
                scope.launch {
                    initializing = false
                    status = "Could not start ads. Check your connection and retry."
                }
            }
        }
    }

    internal fun preload(context: Context) {
        if (!controls.interstitial || !RemoteSettings.state.value.fullScreenAds || !ready || loading || !allowed(context)) return
        if (interstitial != null && SystemClock.elapsedRealtime() - loadedAt < 55 * 60_000L) return
        interstitial = null
        available = false
        loading = true
        val app = context.applicationContext
        InterstitialAd.load(app, AdConfig.INTERSTITIAL_AD_ID,
            AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    if (!controls.interstitial || !RemoteSettings.state.value.fullScreenAds || !allowed(app)) {
                        loading = false
                        return
                    }
                    interstitial = ad
                    loadedAt = SystemClock.elapsedRealtime()
                    loading = false
                    available = true
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading = false
                    status = "Interstitial failed (${error.code}). Tap to retry."
                }
            })
    }

    private fun callbacks(onShown: () -> Unit = {}, onClosed: () -> Unit) = object : FullScreenContentCallback() {
        override fun onAdShowedFullScreenContent() {
            lastShown = SystemClock.elapsedRealtime()
            onShown()
        }
        override fun onAdDismissedFullScreenContent() {
            lastShown = SystemClock.elapsedRealtime()
            busy = false
            onClosed()
        }
        override fun onAdFailedToShowFullScreenContent(error: AdError) {
            busy = false
            status = "Could not show ad (${error.code})."
        }
    }

    // Never queue an ad for later if it is missing at the navigation break.
    internal fun canOffer(context: Context): Boolean {
        if (!controls.interstitial || !RemoteSettings.state.value.fullScreenAds || !ready || busy || !allowed(context)) return false
        val now = SystemClock.elapsedRealtime()
        if (cooldownSeconds() > 0L) return false
        return interstitial != null && now - loadedAt < 55 * 60_000L
    }

    internal fun presentInterstitial(activity: Activity, onShown: () -> Unit = {}) {
        if (!controls.interstitial || busy || !canShow(activity)) return
        preload(activity)
        val ad = interstitial ?: return
        interstitial = null
        available = false
        busy = true
        val app = activity.applicationContext
        ad.fullScreenContentCallback = callbacks(onShown) {
            status = "Interstitial dismissed"
            preload(app)
        }
        try {
            ad.show(activity)
        } catch (e: RuntimeException) {
            busy = false
            status = "Could not open ad."
            preload(app)
        }
    }

    // Load only on an explicit tap. A late response must not open over another screen.
    internal fun testReward(activity: Activity, stillHere: () -> Boolean) {
        if (!BuildConfig.DEBUG || !controls.rewarded || !ready || busy || !canShow(activity)) return
        busy = true
        status = "Loading rewarded test ad…"
        RewardedAd.load(activity.applicationContext, AdConfig.REWARDED_AD_ID,
            AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    busy = false
                    status = "Rewarded ad failed (${error.code}). Tap to retry."
                }
                override fun onAdLoaded(ad: RewardedAd) {
                    if (!controls.rewarded || !stillHere() || !canShow(activity)) {
                        busy = false
                        status = "Rewarded test cancelled"
                        return
                    }
                    var earned = false
                    ad.fullScreenContentCallback = callbacks {
                        status = if (earned) "Test reward earned" else "Closed without a reward"
                    }
                    ad.show(activity) { earned = true }
                }
            })
    }
}

@Composable
fun StickyBannerAd(isPremium: Boolean, modifier: Modifier = Modifier) {
    if (isPremium || !RemoteSettings.state.collectAsState().value.bannerAds) return
    val billing = BillingManager.getInstance(LocalContext.current.applicationContext)
    val eligible by billing.adsEligible.collectAsState()
    if (!eligible) return
    val allowed by ConsentManager.canRequestAds.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(allowed) {
        if (allowed) AdManager.initialize(context.applicationContext)
    }
    if (!allowed || !AdManager.ready || !AdManager.controls.banner) return
    BoxWithConstraints(modifier.fillMaxWidth().heightIn(min = 82.dp), contentAlignment = Alignment.Center) {
        if (maxWidth < 320.dp) {
            LaunchedEffect(Unit) { AdManager.bannerStatus = "Needs 320 dp of screen width" }
            return@BoxWithConstraints
        }
        val owner = LocalLifecycleOwner.current
        val banner = remember(context, owner) {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdConfig.BANNER_AD_ID
            }
        }
        var loaded by remember(banner) { mutableStateOf(false) }
        DisposableEffect(banner, owner) {
            var active = true
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> banner.pause()
                    Lifecycle.Event.ON_RESUME -> banner.resume()
                    else -> Unit
                }
            }
            owner.lifecycle.addObserver(observer)
            banner.adListener = object : AdListener() {
                override fun onAdLoaded() {
                    if (!active) return
                    loaded = true
                    AdManager.bannerStatus = "Loaded"
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (!active) return
                    loaded = false
                    AdManager.bannerStatus = "Failed (${error.code}). Reopen Search and return to retry."
                }
            }
            AdManager.bannerStatus = "Loading…"
            banner.loadAd(AdRequest.Builder().build())
            onDispose {
                active = false
                owner.lifecycle.removeObserver(observer)
                AdManager.bannerStatus = "Waiting"
                banner.destroy()
            }
        }
        if (loaded) {
            AndroidView(factory = { banner }, modifier = Modifier.padding(vertical = 16.dp).size(320.dp, 50.dp))
        }
    }
}

@Composable
internal fun AdMobTestPanel() {
    if (!BuildConfig.DEBUG) return
    val activity = LocalContext.current as? Activity ?: return
    val allowed by ConsentManager.canRequestAds.collectAsState()
    var present by remember { mutableStateOf(true) }
    DisposableEffect(activity) {
        present = true
        onDispose { present = false }
    }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("AdMob test ads", style = MaterialTheme.typography.titleMedium)
            val config by RemoteSettings.state.collectAsState()
            val controls = AdManager.controls
            Text(controls.source, style = MaterialTheme.typography.bodySmall)
            val bannerLabel = when {
                !controls.banner -> "Off (Preview admin)"
                !config.bannerAds -> "Off (Remote Config)"
                !allowed -> "Waiting for consent"
                else -> AdManager.bannerStatus
            }
            Text("Banner: $bannerLabel", style = MaterialTheme.typography.bodySmall)
            if (!config.fullScreenAds) {
                Text("Full-screen ads: Off (Remote Config)", style = MaterialTheme.typography.bodySmall)
                return@Column
            }
            Text("Interstitial: " + (if (controls.interstitial) "Allowed" else "Off") +
                " · Rewarded: " + (if (controls.rewarded) "Allowed" else "Off"),
                style = MaterialTheme.typography.bodySmall)
            Text(AdManager.status, style = MaterialTheme.typography.bodySmall)
            val prefs = remember(activity) {
                activity.getSharedPreferences("aps_ad_rotation", Context.MODE_PRIVATE)
            }
            var remaining by remember { mutableStateOf(AdManager.cooldownSeconds()) }
            LaunchedEffect(AdManager.busy) {
                do {
                    remaining = AdManager.cooldownSeconds()
                    if (remaining > 0L) kotlinx.coroutines.delay(1000L)
                } while (remaining > 0L)
            }
            val count = prefs.getInt("completed_breaks", 0)
            Text(if (count >= 3) "Next eligible tool break: PRO popup" else "Eligible completions: $count / 4",
                style = MaterialTheme.typography.bodySmall)
            if (remaining > 0) Text("Next eligible break in ${remaining}s or later",
                style = MaterialTheme.typography.bodySmall)
            OutlinedButton(
                onClick = { AdManager.previewOffer = true },
                enabled = !AdManager.busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Preview PRO popup") }
            if (!allowed || !AdManager.ready) {
                TextButton(onClick = {
                    if (allowed) AdManager.initialize(activity)
                    else ConsentManager.requestConsent(activity) {
                        if (ConsentManager.canRequestAdsNow()) AdManager.initialize(activity)
                    }
                }) { Text("Retry setup") }
            } else {
                OutlinedButton(
                    onClick = { AdManager.presentInterstitial(activity) },
                    enabled = controls.interstitial && !AdManager.loading && !AdManager.busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(when {
                        AdManager.loading -> "Loading interstitial…"
                        AdManager.available -> "Test interstitial"
                        else -> "Load interstitial"
                    })
                }
                Text("Finish the video to earn one test reward. No PRO access or payment.",
                    style = MaterialTheme.typography.bodySmall)
                OutlinedButton(
                    onClick = { AdManager.testReward(activity) { present } },
                    enabled = controls.rewarded && !AdManager.busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Test rewarded ad") }
            }
        }
    }
}
