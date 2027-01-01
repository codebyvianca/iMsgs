package com.msgs.ndev.app.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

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
            reduceTransparency = prefs.getBoolean("reduce_transparency", false),
            biometricLockEnabled = prefs.getBoolean("biometric_lock_enabled", false),
            profileName = prefs.getString("profile_name", "") ?: "",
            profilePhotoUri = prefs.getString("profile_photo_uri", null),
            preferredSimId = prefs.getInt("preferred_sim_id", -1).takeIf { it >= 0 },
            retentionPolicy = RetentionPolicy.entries.firstOrNull { it.name == prefs.getString("retention_policy", null) }
                ?: RetentionPolicy.FOREVER,
            blockedKeywords = prefs.getString("blocked_keywords", null)
                ?.let { raw -> runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull() }
                .orEmpty(),
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val prev = _settings.value
        val next = transform(prev)
        _settings.value = next
        prefs.edit()
            .putBoolean("onboarding_done", next.onboardingDone)
            .putString("theme_mode", next.themeMode.name)
            .putFloat("liquid_glass_tint", next.liquidGlassTint)
            .putString("bar_layout", next.barLayout.name)
            .putString("landscape_layout", next.landscapeLayout.name)
            .putBoolean("landscape_sidebar", next.showSidebarInLandscape)
            .putString("app_icon", next.appIcon.name)
            .putBoolean("delivery_reports", next.deliveryReports)
            .putBoolean("reduce_motion", next.reduceMotion)
            .putBoolean("reduce_transparency", next.reduceTransparency)
            .putBoolean("biometric_lock_enabled", next.biometricLockEnabled)
            .putString("profile_name", next.profileName)
            .putString("profile_photo_uri", next.profilePhotoUri)
            .putInt("preferred_sim_id", next.preferredSimId ?: -1)
            .putString("retention_policy", next.retentionPolicy.name)
            .putString("blocked_keywords", json.encodeToString(next.blockedKeywords))
            .apply()
        if (prev.appIcon != next.appIcon) {
            applyLauncherIcon(next.appIcon)
        }
    }

    /**
     * Copies a transient Photo Picker URI into app-private storage so it survives process restarts
     * and permission expiry. Uses a timestamped filename so Compose invalidates the cached avatar.
     */
    fun persistProfilePhoto(sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "profile").apply { mkdirs() }
            val dest = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            deleteOldProfilePhotos(keep = dest)
            Uri.fromFile(dest).toString()
        }.getOrNull()
    }

    fun clearProfilePhoto() {
        deleteOldProfilePhotos(keep = null)
        update { it.copy(profilePhotoUri = null) }
    }

    private fun deleteOldProfilePhotos(keep: File?) {
        val dir = File(context.filesDir, "profile")
        dir.listFiles()?.forEach { f ->
            if (keep == null || f.absolutePath != keep.absolutePath) f.delete()
        }
    }

    /** Switches launcher aliases enabling [choice] before disabling the others so the icon never disappears. */
    private fun applyLauncherIcon(choice: AppIconChoice) {
        val pm = context.packageManager
        val pkg = context.packageName
        iconAliasOrder(choice).forEach { (entry, enabled) ->
            val component = ComponentName(pkg, "$pkg${entry.aliasName}")
            val state = if (enabled) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            runCatching {
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }

    companion object {
        fun iconAliasOrder(selected: AppIconChoice): List<Pair<AppIconChoice, Boolean>> =
            listOf(selected to true) + AppIconChoice.entries.filter { it != selected }.map { it to false }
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

    fun getBlockedKeywords(): List<String> = _settings.value.blockedKeywords
}
