package com.aistudio.smarttoolkit.tyvz.model

import android.content.Context
import android.content.res.Configuration
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Theme mode options for APS TOOLS.
 */
enum class ThemeMode(val title: String) {
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

enum class AppLanguage(val nativeName: String, val shortCode: String) {
    ENGLISH("English", "EN"),
    KANNADA("ಕನ್ನಡ", "ಕ"),
    TELUGU("తెలుగు", "తె"),
    TAMIL("தமிழ்", "த"),
    MARATHI("मराठी", "म"),
    HINDI("हिन्दी", "हि")
}

/**
 * Manages user preferences:
 * 1. Pinned/Favorite tools on the home screen.
 * 2. Theme mode (System, Light, Dark) with Material 3 dynamic color support.
 */
data class ToolHistoryEntry(val id: String, val screen: String, val time: Long, val result: String = "")

class AppPreferencesManager(context: Context) {

    private val prefs = context.getSharedPreferences("aps_tools_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(getSavedThemeMode(context))
    val themeMode: StateFlow<ThemeMode> = _themeMode

    private val _language = MutableStateFlow(getSavedLanguage(context))
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _useDynamicColor = MutableStateFlow(prefs.getBoolean(KEY_DYNAMIC_COLOR, true))
    val useDynamicColor: StateFlow<Boolean> = _useDynamicColor.asStateFlow()

    // Store pinned tool IDs (AppScreen names)
    private val _favoriteTools = MutableStateFlow(getSavedFavorites())
    val favoriteTools: StateFlow<Set<String>> = _favoriteTools.asStateFlow()

    // Store recent tool IDs (AppScreen names, ordered from most recent)
    private val _recentTools = MutableStateFlow(getSavedRecentTools())
    val recentTools: StateFlow<List<String>> = _recentTools.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(prefs.getBoolean(KEY_NOTIFICATIONS, true))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private fun getSavedThemeMode(context: Context): ThemeMode {
        val saved = prefs.getString(KEY_THEME_MODE, null)
        val mode = when (saved) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> {
                val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                if (night == Configuration.UI_MODE_NIGHT_YES) ThemeMode.DARK else ThemeMode.LIGHT
            }
        }
        if (saved != mode.name) prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        return mode
    }

    private fun getSavedLanguage(context: Context): AppLanguage {
        val saved = prefs.getString(KEY_LANGUAGE, null)
        if (saved != null) {
            return runCatching { AppLanguage.valueOf(saved) }.getOrDefault(AppLanguage.ENGLISH)
        }
        val deviceLanguage = context.resources.configuration.locales[0]?.language
            ?: Locale.getDefault().language
        val detected = when (deviceLanguage.lowercase(Locale.ROOT)) {
            "kn" -> AppLanguage.KANNADA
            "te" -> AppLanguage.TELUGU
            "ta" -> AppLanguage.TAMIL
            "mr" -> AppLanguage.MARATHI
            "hi" -> AppLanguage.HINDI
            else -> AppLanguage.ENGLISH
        }
        // Persist the first-launch device choice; later manual choices remain stable.
        prefs.edit().putString(KEY_LANGUAGE, detected.name).apply()
        return detected
    }

    private fun getSavedFavorites(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    private fun getSavedRecentTools(): List<String> {
        val raw = prefs.getString(KEY_RECENT_TOOLS, "") ?: ""
        return if (raw.isBlank()) {
            emptyList()
        } else {
            raw.split(",").filter { it.isNotBlank() }.distinct()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
        _language.value = language
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _useDynamicColor.value = enabled
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()
        _notificationsEnabled.value = enabled
    }

    private val _historyEnabled = MutableStateFlow(prefs.getBoolean("history_enabled", true))
    val historyEnabled = _historyEnabled.asStateFlow()
    private val _history = MutableStateFlow(runCatching {
        val array = org.json.JSONArray(prefs.getString("tool_history", "[]") ?: "[]")
        (0 until array.length()).map { i -> array.getJSONObject(i).let { ToolHistoryEntry(it.getString("id"), it.getString("screen"), it.getLong("time"), it.optString("result")) } }
    }.getOrDefault(emptyList()))
    val history = _history.asStateFlow()
    private val _recentTimes = MutableStateFlow(readRecentTimes())
    val recentTimes = _recentTimes.asStateFlow()

    private fun readRecentTimes(): Map<String, Long> {
        val stored = runCatching {
            org.json.JSONObject(prefs.getString("recent_times", "{}") ?: "{}")
        }.getOrNull()
        // Older installations stored visits in history. Recover only real, known
        // timestamps, including when one entry is missing from the newer map.
        val lastActivity = _history.value.filter { it.time > 0L }
            .groupBy { it.screen }.mapValues { (_, rows) -> rows.maxOf { it.time } }
        return _recentTools.value.mapNotNull { name ->
            val time = stored?.optLong(name, 0L)?.takeIf { it > 0L } ?: lastActivity[name]
            time?.let { name to it }
        }.toMap()
    }

    private fun saveRecents(screens: List<String>, times: Map<String, Long>) {
        val obj = org.json.JSONObject()
        times.forEach { (key, value) -> obj.put(key, value) }
        // Persist the list and times together so a new item cannot lose its time.
        prefs.edit()
            .putString(KEY_RECENT_TOOLS, screens.joinToString(","))
            .putString("recent_times", obj.toString())
            .apply()
        _recentTimes.value = times
        _recentTools.value = screens
    }

    init {
        saveRecents(_recentTools.value, _recentTimes.value)
        saveHistory(_history.value.filter { it.result.isNotBlank() })
    }

    private fun saveHistory(entries: List<ToolHistoryEntry>) {
        val array = org.json.JSONArray()
        entries.forEach { array.put(org.json.JSONObject().put("id", it.id).put("screen", it.screen).put("time", it.time).put("result", it.result)) }
        prefs.edit().putString("tool_history", array.toString()).apply()
        _history.value = entries
    }
    fun setHistoryEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("history_enabled", enabled).apply()
        _historyEnabled.value = enabled
    }
    fun deleteHistory(id: String) {
        saveHistory(_history.value.filterNot { it.id == id })
    }
    fun clearHistory() {
        saveHistory(emptyList())
    }
    fun clearRecentTools() {
        saveRecents(emptyList(), emptyMap())
    }

    fun recordResult(screenName: String, result: String) {
        if (!_historyEnabled.value || result.isBlank()) return
        val entry = ToolHistoryEntry(java.util.UUID.randomUUID().toString(), screenName, System.currentTimeMillis(), result)
        saveHistory((listOf(entry) + _history.value).take(200))
    }

    fun recordRecentTool(screenName: String) {
        if (screenName == AppScreen.SPLASH.name || screenName == AppScreen.DASHBOARD.name) return
        val current = _recentTools.value.toMutableList()
        current.remove(screenName)
        current.add(0, screenName)
        val trimmed = current.take(51)
        val times = (_recentTimes.value + (screenName to System.currentTimeMillis())).filterKeys { it in trimmed }
        saveRecents(trimmed, times)
    }

    fun toggleFavorite(screenName: String) {
        val current = _favoriteTools.value.toMutableSet()
        if (current.contains(screenName)) {
            current.remove(screenName)
        } else {
            current.add(screenName)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        _favoriteTools.value = current
    }

    fun isFavorite(screenName: String): Boolean {
        return _favoriteTools.value.contains(screenName)
    }

    companion object {
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_LANGUAGE = "key_language"
        private const val KEY_DYNAMIC_COLOR = "key_dynamic_color"
        private const val KEY_FAVORITES = "key_favorites"
        private const val KEY_RECENT_TOOLS = "key_recent_tools"
        private const val KEY_NOTIFICATIONS = "key_notifications"

        @Volatile
        private var instance: AppPreferencesManager? = null

        fun getInstance(context: Context): AppPreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: AppPreferencesManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
