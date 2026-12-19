package com.aistudio.smarttoolkit.tyvz.billing

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object ProPrices {
    const val MONTHLY = "₹99/month"
    const val YEARLY = "₹499/year"
    const val EQUIVALENT = "₹41.58/month"
    const val SAVING = "Save 58%"
}

internal enum class MemberState { FREE, ACTIVE, GRACE, HOLD, PENDING, EXPIRED }

internal data class Membership(
    val state: MemberState = MemberState.FREE,
    val plan: String? = null,
    val until: Long? = null,
    val renews: Boolean? = null,
    val provider: String? = null,
    val price: String? = null
) {
    val active get() = state == MemberState.ACTIVE || state == MemberState.GRACE
    val date get() = until?.let { SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Date(it)) }
    val term get() = when (plan) {
        "monthly" -> "Monthly"
        "yearly" -> "Yearly"
        else -> null
    }
    fun daysLeft(now: Long): Int? {
        if (renews != false || state != MemberState.ACTIVE || until == null) return null
        return kotlin.math.ceil((until - now).coerceAtLeast(0L) / 86400000.0).toInt()
    }
    fun headline(now: Long): String {
        val days = daysLeft(now)
        return when (state) {
            MemberState.GRACE -> "Update your payment method"
            MemberState.HOLD -> "PRO access is on hold"
            MemberState.PENDING -> "Payment pending"
            MemberState.EXPIRED -> "Your PRO membership has expired"
            MemberState.ACTIVE -> when (days) {
                0, 1 -> "PRO expires within 24 hours"
                2, 3, 4, 5, 6, 7 -> "Your PRO expires in $days days"
                else -> "Enjoy your ad-free tools"
            }
            MemberState.FREE -> "Go ad-free. Get more done."
        }
    }
}
