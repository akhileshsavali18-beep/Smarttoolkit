package com.aistudio.smarttoolkit.tyvz.billing

import com.aistudio.smarttoolkit.tyvz.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Currency
import java.util.concurrent.TimeUnit

internal data class PlayPrices(
    val monthly: String = "₹99", val yearly: String = "₹499",
    val monthMicros: Long = 99_000_000L, val yearMicros: Long = 499_000_000L,
    val currencyCode: String = "INR", val loaded: Boolean = false
) {
    val visible get() = loaded || BuildConfig.DEBUG
    fun label(annual: Boolean) = when {
        !visible -> "Unavailable"
        annual -> "$yearly/year"
        else -> "$monthly/month"
    }
    val saving get() = if (!visible || monthMicros <= 0L) 0 else
        kotlin.math.round(100.0 * (1.0 - yearMicros / (12.0 * monthMicros))).toInt().coerceIn(0, 99)
    val equivalent get() = if (!visible) "View plans" else
        NumberFormat.getCurrencyInstance().apply {
            currency = Currency.getInstance(currencyCode)
            maximumFractionDigits = 2
            minimumFractionDigits = 2
        }.format(yearMicros / 12_000_000.0) + "/month"
}

internal object PlayVerifier {
    private const val URL = "https://billing.akhisave.online/v1/play"
    val configured get() = BuildConfig.PLAY_CHECKOUT && !BuildConfig.DEBUG
    private val http by lazy {
        OkHttpClient.Builder().followRedirects(false).followSslRedirects(false)
            .callTimeout(15, TimeUnit.SECONDS).build()
    }
    fun check(token: String): Membership {
        kotlin.check(configured && token.isNotBlank())
        val request = Request.Builder().url(URL).post(JSONObject().put("token", token)
            .toString().toRequestBody("application/json".toMediaType())).build()
        return http.newCall(request).execute().use { response ->
            kotlin.check(response.isSuccessful)
            val data = JSONObject(requireNotNull(response.body).string())
            kotlin.check(data.getString("product") == BillingManager.PRODUCT_PRO)
            val plan = data.getString("plan")
            kotlin.check(plan == "monthly" || plan == "yearly")
            val state = MemberState.valueOf(data.getString("state"))
            val until = data.optLong("until").takeIf { it > 0L }
            if (state == MemberState.ACTIVE || state == MemberState.GRACE)
                require(until != null && until > System.currentTimeMillis())
            val price = if (data.has("currency")) NumberFormat.getCurrencyInstance().apply {
                currency = Currency.getInstance(data.getString("currency"))
            }.format(data.getDouble("amount")) else null
            Membership(state, plan, until, data.optBoolean("renews"), "Google Play", price)
        }
    }
}
