package com.aistudio.smarttoolkit.tyvz.config

import android.content.Context
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class RemoteFlags(
    val revision: Long = 0,
    val disabledTools: Set<String> = emptySet(),
    val disabledCategories: Set<String> = emptySet(),
    val bannerAds: Boolean = true,
    val fullScreenAds: Boolean = true,
    val proBanners: Boolean = true,
    val autoCheckPreview: Boolean = true,
    val maintenanceUntil: Long = 0
) {
    val maintenance: Boolean get() = maintenanceUntil > System.currentTimeMillis()
}

object RemoteSettings {
    private const val KEY = "aps_preview_v1"
    private val flags = MutableStateFlow(RemoteFlags())
    val state = flags.asStateFlow()
    private val status = MutableStateFlow("Local defaults")
    val connection = status.asStateFlow()
    private var fetching = false
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val expire = Runnable { flags.value = flags.value.copy(maintenanceUntil = 0) }
    private fun applyFlags(value: RemoteFlags) {
        handler.removeCallbacks(expire)
        flags.value = value
        if (value.maintenance) handler.postDelayed(expire, (value.maintenanceUntil - System.currentTimeMillis()).coerceAtLeast(1L))
    }

    internal fun parse(raw: String): RemoteFlags {
        if (raw.isBlank()) return RemoteFlags()
        require(raw.length <= 8192)
        val json = JSONObject(raw)
        require(json.keys().asSequence().all { it in setOf("revision", "disabledTools",
            "disabledCategories", "bannerAds", "fullScreenAds", "proBanners",
            "autoCheckPreview", "maintenanceUntil") })
        fun enabled(key: String) = !json.has(key) || (json.get(key) as Boolean)
        fun number(key: String): Long {
            if (!json.has(key)) return 0L
            val n = json.get(key)
            require(n is Int || n is Long)
            return (n as Number).toLong().also { require(it >= 0) }
        }
        fun ids(key: String): Set<String> {
            if (!json.has(key)) return emptySet()
            val list = json.getJSONArray(key)
            return (0 until list.length()).map { list.get(it) as String }.toSet().also {
                require(it.all { id -> id.matches(Regex("[A-Z0-9_]{1,80}")) })
            }
        }
        val until = number("maintenanceUntil")
        require(until <= System.currentTimeMillis() + 86400000L)
        return RemoteFlags(number("revision"), ids("disabledTools"), ids("disabledCategories"),
            enabled("bannerAds"), enabled("fullScreenAds"), enabled("proBanners"),
            enabled("autoCheckPreview"), until)
    }

    fun refresh(context: Context) {
        if (!com.aistudio.smarttoolkit.tyvz.BuildConfig.DEBUG || fetching) return
        val prefs = context.getSharedPreferences("aps_preview_flags", Context.MODE_PRIVATE)
        applyFlags(runCatching { parse(prefs.getString(KEY, "").orEmpty()) }.getOrDefault(RemoteFlags()))
        fetching = true
        status.value = "Checking…"
        fun fail() {
            fetching = false
            status.value = "Offline or unavailable • using saved settings"
        }
        runCatching {
            val remote = FirebaseRemoteConfig.getInstance()
            remote.setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(60L).setFetchTimeoutInSeconds(10L).build())
                .onSuccessTask { remote.fetchAndActivate() }
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        fail()
                    } else {
                        fetching = false
                        val raw = remote.getString(KEY)
                        runCatching { parse(raw) }.onSuccess {
                            prefs.edit().putString(KEY, raw).apply()
                            applyFlags(it)
                            status.value = if (raw.isBlank()) "Default settings" else "Config loaded"
                        }.onFailure { status.value = "Invalid config • using saved settings" }
                    }
                }
        }.onFailure { fail() }
    }
}
