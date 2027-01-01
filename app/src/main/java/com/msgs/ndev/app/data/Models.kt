package com.msgs.ndev.app.data

import kotlinx.serialization.Serializable

enum class BarLayout(val label: String) {
    COMPACT("Compact"),
    BOTTOM("Bottom"),
    TOP("Top"),
}

enum class LandscapeLayout(val label: String) {
    COMPACT("Compact"),
    BOTTOM("Bottom"),
    TOP("Top"),
    VERTICAL("Vertical tabs"),
}

enum class ThemeModePref(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class AppIconChoice(val label: String, val aliasName: String) {
    DEFAULT("Sage", ".IconDefault"),
    DARK("Obsidian", ".IconDark"),
    CLEAR("Glass", ".IconClear"),
    MINT("Mint", ".IconMint"),
}

enum class RetentionPolicy(val label: String, val days: Int?) {
    FOREVER("Keep forever", null),
    DAYS_30("30 days", 30),
    DAYS_90("90 days", 90),
    YEAR_1("1 year", 365),
}

enum class InboxSection(val label: String) {
    CHATS("Chats"),
    UNREAD("Unread"),
    CODES("Codes"),
    MONEY("Money"),
    ARCHIVED("Archived"),
    SPAM("Spam"),
}

@Serializable
data class ThreadPrefs(
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val muted: Boolean = false,
    val spam: Boolean = false,
    val draft: String = "",
    val readUpToMs: Long? = null,
    val unreadFromMs: Long? = null,
)

data class MessageItem(
    val id: String,
    val address: String,
    val body: String,
    val timestampMs: Long,
    val isMe: Boolean,
    val isRead: Boolean,
    val threadId: String,
    val status: Int, // -1 none, 0 delivered, 32 pending, 64 failed
    val media: List<String> = emptyList(), // "<uri>|<mime>"
    val subscriptionId: Int? = null,
) {
    val delivered: Boolean get() = isMe && status == 0
    val pending: Boolean get() = isMe && status == 32
    val failed: Boolean get() = isMe && status == 64
}

data class ThreadItem(
    val address: String,
    val normalizedAddress: String,
    val nativeThreadId: String,
    val senderName: String,
    val photoUri: String?,
    val lastMessage: String,
    val lastHasMedia: Boolean,
    val timestampMs: Long,
    val unreadCount: Int,
    val isKnownContact: Boolean,
    val prefs: ThreadPrefs = ThreadPrefs(),
)

data class ContactItem(
    val name: String,
    val number: String,
    val photoUri: String?,
)

data class OtpItem(
    val code: String,
    val serviceName: String,
    val validityMinutes: Int?,
    val timestampMs: Long,
    val expiresAtMs: Long,
    val address: String,
)

data class TransactionItem(
    val id: String,
    val amount: String,
    val isCredit: Boolean,
    val accountLabel: String,
    val senderName: String,
    val timestampMs: Long,
    val address: String,
    val category: String = "Other",
)

data class AppSettings(
    val onboardingDone: Boolean = false,
    val themeMode: ThemeModePref = ThemeModePref.SYSTEM,
    val liquidGlassTint: Float = 0.44f, // 0 = Clear, 1 = Tinted
    val barLayout: BarLayout = BarLayout.BOTTOM,
    val landscapeLayout: LandscapeLayout = LandscapeLayout.VERTICAL,
    val showSidebarInLandscape: Boolean = true,
    val appIcon: AppIconChoice = AppIconChoice.DEFAULT,
    val deliveryReports: Boolean = true,
    val reduceMotion: Boolean = false,
    val reduceTransparency: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val profileName: String = "",
    val profilePhotoUri: String? = null,
    val preferredSimId: Int? = null,
    val retentionPolicy: RetentionPolicy = RetentionPolicy.FOREVER,
    val blockedKeywords: List<String> = emptyList(),
)
