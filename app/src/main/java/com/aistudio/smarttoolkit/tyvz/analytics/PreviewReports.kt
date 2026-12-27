package com.aistudio.smarttoolkit.tyvz.analytics

import android.content.Context
import android.os.Build
import android.os.SystemClock
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.billing.MemberState
import com.aistudio.smarttoolkit.tyvz.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object PreviewReports {
    private val message = MutableStateFlow("Off")
    val status = message.asStateFlow()
    private val identity = MutableStateFlow("")
    val uid = identity.asStateFlow()
    private var opened = false
    private var backgroundAt: Long? = null

    // Do not count rotations or brief trips to another activity as a new app open.
    fun onBackground() {
        if (BuildConfig.DEBUG) backgroundAt = SystemClock.elapsedRealtime()
    }

    fun onForeground(ctx: Context) {
        if (!BuildConfig.DEBUG) return
        val previous = backgroundAt
        backgroundAt = null
        val returned = previous != null && SystemClock.elapsedRealtime() - previous >= 30_000L
        start(ctx, newForegroundSession = returned)
    }
    private var generation = 0
    private val catalog by lazy { mapOf(
        "PHOTO_COMPRESSOR" to ("Photo Compressor" to "IMAGE_TOOLS"),
        "IMAGE_RESIZER" to ("Image Resizer" to "IMAGE_TOOLS"),
        "IMAGE_CROPPER" to ("Image Cropper" to "IMAGE_TOOLS"),
        "IMAGE_CONVERTER" to ("Image Converter" to "IMAGE_TOOLS"),
        "IMAGE_ROTATE" to ("Image Rotate" to "IMAGE_TOOLS"),
        "IMAGE_FLIP" to ("Image Flip" to "IMAGE_TOOLS"),
        "IMAGE_WATERMARK" to ("Image Watermark" to "IMAGE_TOOLS"),
        "IMAGE_METADATA_VIEWER" to ("Image Metadata Viewer" to "IMAGE_TOOLS"),
        "IMAGE_METADATA_REMOVER" to ("Image Metadata Remover" to "IMAGE_TOOLS"),
        "IMAGE_MERGER" to ("Image Merger" to "IMAGE_TOOLS"),
        "PDF_UNLOCK" to ("PDF Unlock" to "PDF_TOOLS"),
        "PDF_PROTECT" to ("PDF Password Protect" to "PDF_TOOLS"),
        "PDF_WATERMARK" to ("PDF Watermark" to "PDF_TOOLS"),
        "PDF_REORDER" to ("PDF Reorder" to "PDF_TOOLS"),
        "PDF_ROTATE" to ("PDF Rotate" to "PDF_TOOLS"),
        "PDF_EXTRACTOR" to ("PDF Page Extractor" to "PDF_TOOLS"),
        "PDF_COMPRESSOR" to ("PDF Compressor" to "PDF_TOOLS"),
        "PDF_TO_IMAGE" to ("PDF to Image" to "PDF_TOOLS"),
        "PDF_SPLITTER" to ("PDF Splitter" to "PDF_TOOLS"),
        "PDF_MERGER" to ("PDF Merger" to "PDF_TOOLS"),
        "IMAGE_TO_PDF" to ("Image to PDF Converter" to "PDF_TOOLS"),
        "SCAN_HISTORY" to ("Scan History" to "QR_SCANNER"),
        "CONTACT_QR_GENERATOR" to ("Contact QR Generator" to "QR_SCANNER"),
        "QR_IMAGE_SCANNER" to ("QR Scanner from Image" to "QR_SCANNER"),
        "WIFI_QR_GENERATOR" to ("Wi-Fi QR Generator" to "QR_SCANNER"),
        "BARCODE_SCANNER" to ("Barcode Scanner" to "QR_SCANNER"),
        "BARCODE_GENERATOR" to ("Barcode Generator" to "QR_SCANNER"),
        "QR_CODE_TOOL" to ("QR Code Generator & Scanner" to "QR_SCANNER"),
        "GST_CALCULATOR" to ("GST Calculator" to "FINANCE_BUSINESS"),
        "LOAN_EMI_CALCULATOR" to ("Loan / EMI Calculator" to "FINANCE_BUSINESS"),
        "DISCOUNT_CALCULATOR" to ("Discount Calculator" to "FINANCE_BUSINESS"),
        "SPLIT_BILL" to ("Bill Splitter & Tip Calculator" to "FINANCE_BUSINESS"),
        "AGE_CALCULATOR" to ("Age Calculator" to "DAILY_UTILITIES"),
        "UNIT_CONVERTER" to ("Unit Converter" to "DAILY_UTILITIES"),
        "TALLY_COUNTER" to ("Digital Tally Counter" to "DAILY_UTILITIES"),
        "PERCENTAGE_CALCULATOR" to ("Percentage Calculator" to "MATH_EDUCATION"),
        "PROFIT_LOSS_CALCULATOR" to ("Profit & Loss Calculator" to "FINANCE_BUSINESS"),
        "CGPA_PERCENTAGE_CALCULATOR" to ("CGPA to Percentage Calculator" to "MATH_EDUCATION"),
        "FUEL_COST_PLANNER" to ("Fuel Cost & Mileage Planner" to "FINANCE_BUSINESS"),
        "DAY_FINDER" to ("Day Finder" to "DAILY_UTILITIES"),
        "WORLD_CLOCK" to ("World Clock / Timezone Difference" to "DAILY_UTILITIES"),
        "NOTES_COUNTER" to ("Notes & Word Counter" to "FINANCE_BUSINESS"),
        "EVENT_COUNTDOWN" to ("Event Countdown Timer" to "DAILY_UTILITIES"),
        "PRIME_FACTOR_FINDER" to ("Prime Number & Factor Finder" to "MATH_EDUCATION"),
        "INFLATION_CALCULATOR" to ("Inflation & Purchasing Power" to "FINANCE_BUSINESS"),
        "TIP_CALCULATOR" to ("Simple Tip & Round-Up Calculator" to "FINANCE_BUSINESS"),
        "ASPECT_RATIO_CALCULATOR" to ("Aspect Ratio Calculator" to "MATH_EDUCATION"),
        "MULTIPLICATION_TABLE" to ("Multiplication Table Generator" to "MATH_EDUCATION"),
        "FACTORIAL_EVEN_ODD" to ("Factorial & Even/Odd Checker" to "MATH_EDUCATION"),
        "LEAP_YEAR_CHECKER" to ("Leap Year Checker" to "DAILY_UTILITIES"),
        "SLEEP_CYCLE_CALCULATOR" to ("Sleep Cycle Calculator" to "DAILY_UTILITIES")
    ) }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("aps_preview_reports", Context.MODE_PRIVATE)

    private val sharing = MutableStateFlow(false)
    val sharePlan = sharing.asStateFlow()
    private val planMessage = MutableStateFlow("Off")
    val planStatus = planMessage.asStateFlow()
    private var application: Context? = null
    private var planGeneration = 0

    private val details = MutableStateFlow(false)
    val shareDetails = details.asStateFlow()

    fun enableDetails(ctx: Context, enabled: Boolean) {
        if (!BuildConfig.DEBUG || !sharing.value) return
        prefs(ctx).edit().putBoolean("share_details", enabled).apply()
        details.value = enabled
        reportPlan()
    }

    fun enablePlan(ctx: Context, enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        if (enabled && !prefs(ctx).getBoolean("enabled", false)) return
        prefs(ctx).edit().putBoolean("share_plan", enabled).apply()
        if (!enabled) {
            details.value = false
            prefs(ctx).edit().remove("share_details").apply()
        }
        planGeneration++
        sharing.value = enabled
        planMessage.value = if (enabled) "Waiting for preview sync" else "Off"
        if (enabled) reportPlan()
    }

    fun reportPlan() {
        if (!BuildConfig.DEBUG || !opened || !sharing.value) return
        val ctx = application ?: return
        val id = identity.value
        if (id.isEmpty() || !prefs(ctx).getBoolean("share_plan", false)) return
        val billing = BillingManager.getInstance(ctx)
        val tier = when {
            billing.isPremium.value -> "PRO"
            billing.adsEligible.value && billing.membership.value.state in
                setOf(MemberState.FREE, MemberState.EXPIRED) -> "Free"
            else -> "Unknown"
        }
        val request = ++planGeneration
        planMessage.value = "Sending…"
        try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null || !user.isAnonymous || user.uid != id) {
                planMessage.value = "Preview identity unavailable"
                return
            }
            val fields = mutableMapOf<String, Any>("tier" to tier, "reported_at" to FieldValue.serverTimestamp())
            if (details.value && prefs(ctx).getBoolean("share_details", false)) {
                val member = billing.membership.value
                fields["state"] = when {
                    tier == "Unknown" && member.state !in setOf(MemberState.PENDING, MemberState.HOLD) -> "UNKNOWN"
                    else -> member.state.name
                }
                fields["term"] = member.plan?.takeIf { it == "monthly" || it == "yearly" } ?: "unknown"
                fields["renewal"] = when (member.renews) {
                    true -> "on"
                    false -> "off"
                    null -> "unknown"
                }
                member.until?.takeIf { it > 0L }?.let { fields["expires_ms"] = it }
            }
            FirebaseFirestore.getInstance("default").collection("preview_plan_status").document(id)
                .set(fields)
                .addOnCompleteListener { task ->
                    if (request != planGeneration) return@addOnCompleteListener
                    val error = (task.exception as? FirebaseFirestoreException)?.code?.name ?: "UNKNOWN"
                    planMessage.value = if (task.isSuccessful) "Synced · $tier" else "Failed · $error"
                }
        } catch (_: Exception) {
            planMessage.value = "Plan sync failed"
        }
    }

    fun setEnabled(ctx: Context, value: Boolean) {
        if (!BuildConfig.DEBUG) return
        prefs(ctx).edit().putBoolean("enabled", value).apply()
        if (!value) enablePlan(ctx, false)
        generation++
        identity.value = ""
        message.value = "Off"
        opened = false
        if (value) start(ctx)
    }

    fun start(ctx: Context, newForegroundSession: Boolean = false) {
        if (!BuildConfig.DEBUG || !prefs(ctx).getBoolean("enabled",false) || (opened && !newForegroundSession) ||
            message.value == "Connecting…" || message.value == "Checking access…") return
        application = ctx.applicationContext
        sharing.value = prefs(ctx).getBoolean("share_plan", false)
        details.value = sharing.value && prefs(ctx).getBoolean("share_details", false)
        val session = ++generation
        try {
            val auth = FirebaseAuth.getInstance()
            val current = auth.currentUser
            if (current != null) {
                if (!current.isAnonymous) {
                    message.value = "Unavailable with a signed-in account"
                    return
                }
                identity.value = current.uid
                send(null)
                return
            }
            message.value = "Connecting…"
            auth.signInAnonymously().addOnCompleteListener { task ->
                if (session != generation) return@addOnCompleteListener
                val user = if (task.isSuccessful) task.result.user else null
                if (user == null || !user.isAnonymous) {
                    message.value = "Connection failed"
                } else {
                    identity.value = user.uid
                    send(null)
                }
            }
        } catch (_: Exception) {
            message.value = "Connection failed"
        }
    }

    fun tool(id: String) {
        if (!BuildConfig.DEBUG || !opened) return
        send(catalog[id] ?: return)
    }

    private fun syncFailure(stage: String, failure: Throwable?) {
        opened = false
        val error = failure?.let { cause ->
            generateSequence<Throwable>(cause) { it.cause }.take(8)
                .filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        }
        val code = error?.code?.name ?: failure?.javaClass?.simpleName ?: "UNKNOWN"
        message.value = "Sync failed ($stage · $code)"
    }

    private fun send(tool: Pair<String, String>?) {
        val id = identity.value
        if (id.isEmpty()) return
        val session = generation
        message.value = "Checking access…"
        try {
            // Preview rules and the admin panel use a named database, not (default).
            val db = FirebaseFirestore.getInstance("default")
            val install = db.collection("preview_analytics_users").document(id)
            val event = db.collection("preview_analytics_events").document()
            val base = mapOf<String, Any>("install_id" to id, "app_version" to BuildConfig.VERSION_NAME,
                "version_code" to BuildConfig.VERSION_CODE)
            val time = FieldValue.serverTimestamp()
            val fields = base + mapOf("timestamp" to time,
                "event_name" to if (tool == null) "app_open" else "tool_opened")
            db.runTransaction { tx ->
                val exists = tx.get(install).exists()
                val data = base + mapOf("android_version" to Build.VERSION.SDK_INT.toString(), "last_seen" to time)
                if (exists) tx.update(install, data)
                else tx.set(install, data + ("created_at" to time))
                if (tool == null) tx.set(event, fields)
                else tx.set(event, fields + mapOf("tool_name" to tool.first, "category" to tool.second))
                true
            }.addOnCompleteListener { result ->
                if (generation != session) return@addOnCompleteListener
                if (result.isSuccessful) {
                    opened = true
                    if (tool == null) reportPlan()
                    message.value = if (tool == null) "App open synced" else "Tool open synced"
                } else {
                    syncFailure("transaction", result.exception)
                }
            }
        } catch (e: Exception) {
            syncFailure("setup", e)
        }
    }
}
