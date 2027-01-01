# iMsgs

Private SMS & MMS for Android. Built natively in Kotlin and Jetpack Compose with [Glasmio](https://github.com/NEORUAA/Glasmio) Liquid Glass and a calm Sage + Cream palette.

Everything runs on-device — OTP extraction, bank transaction summaries, scam link warnings, and local preferences stay on your phone (`android:allowBackup="false"`).

[Features](#features) · [Architecture](#architecture) · [Build](#build) · [Privacy](PRIVACY.md)

---

## Screenshots

Captured on Android 17 (CPH2745). Names, phone numbers, sender IDs, and message bodies are blurred.

<table>
  <tr>
    <td align="center"><img src="screenshots/real_inbox_light.png" width="230" alt="Inbox in light mode (redacted)"><br><sub>Inbox · Light</sub></td>
    <td align="center"><img src="screenshots/real_inbox_dark.png" width="230" alt="Inbox in dark mode (redacted)"><br><sub>Inbox · Dark</sub></td>
    <td align="center"><img src="screenshots/real_menu_light.png" width="230" alt="In-window Glasmio menu (redacted)"><br><sub>In-Window Menu</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/real_conversation_light.png" width="230" alt="Conversation view (redacted)"><br><sub>Conversation</sub></td>
    <td align="center"><img src="screenshots/real_settings_light.png" width="230" alt="Settings in light mode"><br><sub>Settings · Light</sub></td>
    <td align="center"><img src="screenshots/real_settings_dark.png" width="230" alt="Settings in dark mode"><br><sub>Settings · Dark</sub></td>
  </tr>
</table>

---

## Features

**Design & Glass**
- Single Glasmio `LayerBackdrop` pipeline across the floating dock, top pills, conversation header/composer, and in-window menus (no cross-window ghost bleed).
- Live **Clear ↔ Tinted** slider adjusting blur radius, refraction depth, and surface tint.
- Sage + Cream System, Light, and Dark modes with WCAG-checked contrast, `Google Sans Flex`, and `tabular-nums`.
- Alternate launcher icons (**Sage**, **Obsidian**, **Glass**, **Mint**).
- Portrait (`Compact`, `Bottom`, `Top`) and landscape (`Compact`, `Bottom`, `Top`, `Vertical tabs`) layouts, optional landscape sidebar, and **Reduce motion**.

**Messaging**
- Default SMS app flow with a Glasmio prompt until granted, a persistent banner when dismissed for the session, and live `ON_RESUME` refresh.
- **3-second Undo Send** above the composer. Restores text and attachments on Undo; preserves unsent text as a draft if you leave the thread.
- MMS photos (up to 3 via Android's system photo picker — no storage permission).
- Per-thread drafts, optional delivery reports, search across names/numbers/bodies, copy number, and share message.

**On-Device Intelligence**
- **Money** — Day / Week / Month totals (Received, Spent, Net) with Indian lakh/crore INR grouping. Parser ignores promotional senders (`-P`), offer prefixes, `"OTP sent"`, and `Avl Bal:` lines.
- **Codes** — Active OTP extraction with expiry countdown and one-tap copy.
- **Unread** — Dedicated tab with live dock badge count.
- **Thread actions** — Pin, Archive, Mute, Mark read/unread, Report spam, and Delete.

**Notifications & Safety**
- Inline Quick Reply, one-tap Copy OTP, and async Mark Read (`goAsync()`).
- Active-conversation suppression so open threads never trigger redundant notifications.
- Quiet handling for muted, spam, and promotional (`-P`) senders.
- System block list integration and phishing/scam link warnings for unknown senders.

**Performance**
- `180ms` debounced `ContentObserver` with `Mutex`-guarded sync.
- Dynamic `onSizeChanged` composer clearance so new messages never sit behind multi-line drafts or Undo Send.
- Memoized Money totals hoisted above `LazyColumn`.
- `BubbleUtils` 5-minute grouping helper and `BackupHelper` local JSON export/import.

---

## Architecture

The native app lives in `native/`:

```text
native/app/src/main/java/com/msgs/ndev/app/
├── data/          MessagesRepository, Parsers, SettingsStore, BackupHelper, Models
├── ui/glass/      GlasmioGlass (LayerBackdrop), GlassChrome, LiquidControls
├── ui/theme/      MessagesTheme (GlasmioTheme + Sage & Cream tokens)
├── ui/screens/    InboxShell, ConversationScreen, OnboardingScreens, SettingsScreen, BubbleUtils
└── *Receiver.kt   SMS/MMS, QuickReply, CopyOtp, MarkRead, ActiveConversationManager
```

Tests live in `native/app/src/test/java/com/msgs/ndev/app/` (parser rules, Indian INR grouping, active-conversation matching, WCAG contrast, icon alias ordering).

---

## Build

Requires **JDK 21** and **Android SDK (API 37.1)**.

```bash
git clone https://github.com/workbydivyanshu/Messages-FlutterApp.git
cd Messages-FlutterApp/native

# Unit tests + debug APK
./gradlew :app:testDebugUnitTest :app:assembleDebug

# Install on a connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Stack: Kotlin 2.4 · Jetpack Compose (BOM `2026.09.00`) · Glasmio `0.1.7` (`glasmio-icons` excluded) · `kotlinx.serialization` · Gradle 9.8.2 · AGP 9.4.1 · `minSdk 26` / `targetSdk 36`.

---

## Privacy

All parsing, OTP detection, scam warnings, and financial summaries execute on-device. No analytics, ads, crash reporting, or cloud backups (`android:allowBackup="false"`). See [PRIVACY.md](PRIVACY.md).

---

## Credits & License

- Glass rendering by [Glasmio](https://github.com/NEORUAA/Glasmio) (Apache 2.0).
- Sync, composer, and notification patterns informed by [Quik](https://github.com/octoshrimpy/quik) (GPL-3.0).
- Forked from [Najeer-k11/Messages-FlutterApp](https://github.com/Najeer-k11/Messages-FlutterApp).
- [Google Sans Flex](https://fonts.google.com/specimen/Google+Sans+Flex) (OFL-1.1).

Licensed under [LICENSE](LICENSE). Maintained by [Divyanshu](https://github.com/workbydivyanshu).
