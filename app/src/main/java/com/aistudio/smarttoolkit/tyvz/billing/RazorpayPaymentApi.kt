package com.aistudio.smarttoolkit.tyvz.billing

import com.aistudio.smarttoolkit.tyvz.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Authenticated client for the Cloudflare payment Worker.
 * The base URL stays blank until the Worker is configured and deployed.
 * Never put Razorpay Key Secret or Firebase service-account credentials in this app.
 */
object RazorpayPaymentApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    data class IntroOrder(val orderId: String, val amount: Int, val currency: String, val keyId: String)
    data class SubscriptionCheckout(val subscriptionId: String, val keyId: String, val shortUrl: String)
    data class SubscriptionStatus(val hasSubscription: Boolean, val introExpired: Boolean, val status: String, val plan: String, val expiresAt: Long)

    private fun endpoint(path: String): String {
        val base = BuildConfig.PAYMENT_API_BASE_URL.trim().trimEnd('/')
        if (base.isBlank() || !base.startsWith("https://")) {
            throw IllegalStateException("The payment service is not ready yet. Please try again later.")
        }
        return "$base$path"
    }

    private suspend fun firebaseIdToken(): String = suspendCancellableCoroutine { continuation ->
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            continuation.resumeWithException(IllegalStateException("Sign in to your account before paying."))
            return@suspendCancellableCoroutine
        }
        user.getIdToken(false)
            .addOnSuccessListener { result ->
                val token = result.token
                if (token.isNullOrBlank()) {
                    if (continuation.isActive) continuation.resumeWithException(IOException("Sign-in verification failed."))
                } else if (continuation.isActive) continuation.resume(token)
            }
            .addOnFailureListener { error ->
                if (continuation.isActive) continuation.resumeWithException(error)
            }
    }

    suspend fun createIntroOrder(): IntroOrder = withContext(Dispatchers.IO) {
        val token = firebaseIdToken()
        val response = execute("/orders", token, JSONObject().put("plan", "intro"))
        val orderId = response.optString("orderId")
        val keyId = response.optString("keyId")
        val amount = response.optInt("amount")
        val currency = response.optString("currency")
        if (orderId.isBlank() || keyId.isBlank() || amount != 900 || currency != "INR") {
            throw IOException("The server returned invalid payment details.")
        }
        IntroOrder(orderId, amount, currency, keyId)
    }

    suspend fun getSubscriptionStatus(): SubscriptionStatus = withContext(Dispatchers.IO) {
        val token = firebaseIdToken()
        val response = execute("/subscription/status", token, JSONObject())
        SubscriptionStatus(
            response.optBoolean("hasSubscription", false),
            response.optBoolean("introExpired", false),
            response.optString("status", "none"),
            response.optString("plan", "none"),
            response.optLong("expiresAt", 0L)
        )
    }

    suspend fun createSubscription(plan: String): SubscriptionCheckout = withContext(Dispatchers.IO) {
        require(plan == "monthly" || plan == "yearly") { "Invalid subscription plan." }
        val token = firebaseIdToken()
        val response = execute("/subscriptions/create", token, JSONObject().put("plan", plan))
        val subscriptionId = response.optString("subscriptionId")
        val keyId = response.optString("keyId")
        val shortUrl = response.optString("shortUrl")
        if (subscriptionId.isBlank() || keyId.isBlank()) {
            throw IOException("The server returned invalid subscription details.")
        }
        SubscriptionCheckout(subscriptionId, keyId, shortUrl)
    }

    suspend fun verifyIntroPayment(orderId: String, paymentId: String, signature: String): Boolean =
        withContext(Dispatchers.IO) {
            if (orderId.isBlank() || paymentId.isBlank() || signature.isBlank()) {
                throw IllegalArgumentException("Required payment verification details are missing.")
            }
            val token = firebaseIdToken()
            val payload = JSONObject()
                .put("razorpay_order_id", orderId)
                .put("razorpay_payment_id", paymentId)
                .put("razorpay_signature", signature)
            val response = execute("/verify", token, payload)
            response.optBoolean("verified", false) && response.optString("status") == "active"
        }

    private fun execute(path: String, token: String, payload: JSONObject): JSONObject {
        val request = Request.Builder()
            .url(endpoint(path))
            .header("Authorization", "Bearer $token")
            .post(payload.toString().toRequestBody(jsonType))
            .build()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val code = runCatching { JSONObject(raw).optString("error") }.getOrDefault("")
                val message = when (code) {
                    "INTRO_ALREADY_REDEEMED" -> "This account has already used the introductory offer."
                    "UNAUTHORIZED" -> "Your session has expired. Sign in again."
                    else -> "Payment request failed (HTTP ${response.code})."
                }
                throw IOException(message)
            }
            return try { JSONObject(raw) }
            catch (_: Exception) { throw IOException("The payment service returned an invalid response.") }
        }
    }
}