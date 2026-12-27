package com.aistudio.smarttoolkit.tyvz.billing

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// The reviewer entitlement is not a purchase and must never be inferred from sign-in alone.
internal const val REVIEW_SOURCE = "reviewer_demo"
internal const val REVIEW_PROVIDER = "Review access"

internal fun confirmedReviewMembership(
    source: String?, status: String?, until: Long?, confirmed: Boolean, now: Long
): Membership = if (confirmed && source == REVIEW_SOURCE && status == "active" &&
    until != null && until > now) {
    Membership(state = MemberState.ACTIVE, until = until, provider = REVIEW_PROVIDER)
} else Membership()

/**
 * Uses an isolated Firebase app so reviewer sign-in cannot replace the main Firebase
 * identity, affect Preview reports, or change the Google Play account. Only the
 * server-owned review_access/{uid} document with the explicit review marker grants access.
 */
internal object ReviewerAccess {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var auth: FirebaseAuth? = null
    private var db: FirebaseFirestore? = null
    private var listener: ListenerRegistration? = null
    private var expiry: Job? = null
    private var generation = 0

    private val _membership = MutableStateFlow(Membership())
    val membership = _membership.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _signedIn = MutableStateFlow(false)
    val signedIn = _signedIn.asStateFlow()
    private val _status = MutableStateFlow("")
    val status = _status.asStateFlow()

    fun start(context: Context) {
        if (auth != null) return
        try {
            val app = FirebaseApp.getApps(context).firstOrNull { it.name == "aps-reviewer" }
                ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, "aps-reviewer")
            val reviewAuth = FirebaseAuth.getInstance(app)
            // The APS Tools console uses the named database, not (default).
            db = FirebaseFirestore.getInstance(app, "default")
            auth = reviewAuth
            reviewAuth.currentUser?.let { observe(it.uid) }
        } catch (_: Exception) {
            _status.value = "Reviewer access unavailable. Try again later."
        }
    }

    fun signIn(context: Context, email: String, password: String) {
        if (_busy.value || _signedIn.value) return
        start(context.applicationContext)
        val a = auth ?: return
        if (_busy.value || _signedIn.value) return
        val id = ++generation
        _busy.value = true
        _status.value = "Checking reviewer access…"
        a.signInWithEmailAndPassword(email.trim(), password).addOnCompleteListener { task ->
            if (generation != id) return@addOnCompleteListener
            val user = task.resultOrNull()?.user
            if (user == null) end("Could not sign in. Check the reviewer credentials.")
            else observe(user.uid)
        }
    }

    // A failed Task must not have its result accessed.
    private fun <T> com.google.android.gms.tasks.Task<T>.resultOrNull(): T? =
        if (isSuccessful) result else null

    private fun observe(uid: String) {
        val store = db ?: return end("Reviewer access unavailable.")
        listener?.remove()
        expiry?.cancel()
        val id = ++generation
        _signedIn.value = true
        _busy.value = true
        _membership.value = Membership()
        _status.value = "Checking reviewer access…"
        listener = store.collection("review_access").document(uid)
            .addSnapshotListener(MetadataChanges.INCLUDE) { doc, error ->
                if (generation != id || auth?.currentUser?.uid != uid) return@addSnapshotListener
                if (error != null || doc == null) {
                    end("Could not verify reviewer access. Sign in again.")
                    return@addSnapshotListener
                }
                expiry?.cancel()
                // Do not grant reviewer benefits from cached or locally modified data.
                if (doc.metadata.isFromCache || doc.metadata.hasPendingWrites()) {
                    _membership.value = Membership()
                    _busy.value = false
                    _status.value = "Waiting for server. Check your connection."
                    return@addSnapshotListener
                }
                val until = when (val value = doc.get("expiresAt")) {
                    is Number -> value.toLong()
                    is Timestamp -> value.toDate().time
                    else -> null
                }
                val grant = confirmedReviewMembership(
                    doc.get("source") as? String, doc.get("status") as? String, until, true,
                    System.currentTimeMillis()
                )
                if (!grant.active) {
                    end("This account has no active reviewer access.")
                    return@addSnapshotListener
                }
                _membership.value = grant
                _busy.value = false
                _status.value = "Reviewer PRO access active. No purchase was made."
                expiry = scope.launch {
                    delay((requireNotNull(until) - System.currentTimeMillis()).coerceAtLeast(0))
                    if (generation == id) end("Reviewer access expired.")
                }
            }
    }

    private fun end(message: String) {
        ++generation
        listener?.remove()
        listener = null
        expiry?.cancel()
        expiry = null
        _membership.value = Membership()
        auth?.signOut()
        _signedIn.value = false
        _busy.value = false
        _status.value = message
    }

    fun signOut() = end("Reviewer signed out.")
}
