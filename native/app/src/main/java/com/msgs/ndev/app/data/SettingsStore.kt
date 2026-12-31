package com.msgs.ndev.app.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SettingsStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("messages_native_settings", Context.MODE_PRIVATE)
    private val threadPrefsStore = context.getSharedPreferences("messages_native_thread_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings {
        return AppSettings(
            onboardingDone = prefs.getBoolean("onboarding_done", false),
            themeMode = ThemeModePref.entries.firstOrNull { it.name == prefs.getString("theme_mode", null) }
                ?: ThemeModePref.SYSTEM,
            oledBlack = prefs.getBoolean("oled_black", false),
            useWallpaperAccent = prefs.getBoolean("wallpaper_accent", false),
            glassStyle = GlassStyle.entries.firstOrNull { it.name == prefs.getString("glass_style", null) }
                ?: GlassStyle.LIQUID,
            liquidGlassTint = prefs.getFloat("liquid_glass_tint", 0.44f).coerceIn(0f, 1f),
            barLayout = BarLayout.entries.firstOrNull { it.name == prefs.getString("bar_layout", null) }
                ?: BarLayout.BOTTOM,
            landscapeLayout = LandscapeLayout.entries.firstOrNull { it.name == prefs.getString("landscape_layout", null) }
                ?: LandscapeLayout.VERTICAL,
            showSidebarInLandscape = prefs.getBoolean("landscape_sidebar", true),
            appIcon = AppIconChoice.entries.firstOrNull { it.name == prefs.getString("app_icon", null) }
                ?: AppIconChoice.DEFAULT,
            deliveryReports = prefs.getBoolean("delivery_reports", true),
            reduceMotion = prefs.getBoolean("reduce_motion", false),
            profileName = prefs.getString("profile_name", "") ?: "",
            profilePhotoUri = prefs.getString("profile_photo_uri", null),
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val prev = _settings.value
        val next = transform(prev)
        _settings.value = next
        prefs.edit()
            .putBoolean("onboarding_done", next.onboardingDone)
            .putString("theme_mode", next.themeMode.name)
            .putBoolean("oled_black", next.oledBlack)
            .putBoolean("wallpaper_accent", next.useWallpaperAccent)
            .putString("glass_style", next.glassStyle.name)
            .putFloat("liquid_glass_tint", next.liquidGlassTint)
            .putString("bar_layout", next.barLayout.name)
            .putString("landscape_layout", next.landscapeLayout.name)
            .putBoolean("landscape_sidebar", next.showSidebarInLandscape)
            .putString("app_icon", next.appIcon.name)
            .putBoolean("delivery_reports", next.deliveryReports)
            .putBoolean("reduce_motion", next.reduceMotion)
            .putString("profile_name", next.profileName)
            .putString("profile_photo_uri", next.profilePhotoUri)
            .apply()
        if (prev.appIcon != next.appIcon) {
            applyLauncherIcon(next.appIcon)
        }
    }

    /** Switches the enabled launcher `<activity-alias>` without killing the active session immediately. */
    private fun applyLauncherIcon(choice: AppIconChoice) {
        val pm = context.packageManager
        val pkg = context.packageName
        AppIconChoice.entries.forEach { entry ->
            val component = ComponentName(pkg, "$pkg${entry.aliasName}")
            val state = if (entry == choice) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            runCatching {
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }

    fun loadAllThreadPrefs(): Map<String, ThreadPrefs> {
        val out = mutableMapOf<String, ThreadPrefs>()
        for ((k, v) in threadPrefsStore.all) {
            val raw = v as? String ?: continue
            runCatching { json.decodeFromString<ThreadPrefs>(raw) }.getOrNull()?.let { out[k] = it }
        }
        return out
    }

    fun updateThreadPrefs(normalizedAddress: String, transform: (ThreadPrefs) -> ThreadPrefs) {
        val current = threadPrefsStore.getString(normalizedAddress, null)
            ?.let { runCatching { json.decodeFromString<ThreadPrefs>(it) }.getOrNull() }
            ?: ThreadPrefs()
        val next = transform(current)
        threadPrefsStore.edit().putString(normalizedAddress, json.encodeToString(next)).apply()
    }
}
