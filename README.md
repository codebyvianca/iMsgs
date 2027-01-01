# iMsgs

![iMsgs: Private SMS & Liquid Glass for Android](screenshots/banner.png)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Android_17-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Glasmio](https://img.shields.io/badge/Glass-Glasmio-4B6850?style=for-the-badge)](https://github.com/NEORUAA/Glasmio)
[![Privacy](https://img.shields.io/badge/Privacy-100%25_On--Device-3E6B47?style=for-the-badge)](PRIVACY.md)

**iMsgs** is a fast, private, Apple-inspired SMS & MMS app for Android built in native **Kotlin + Jetpack Compose** with real **Glasmio Liquid Glass** optics in a calm **Sage + Cream** light & dark palette.

Everything runs **100% on-device** — OTP extraction, bank/UPI Money summaries, scam warnings, and local JSON backup export/import never leave your phone (`android:allowBackup="false"`).

**[Source (`workbydivyanshu/Messages-FlutterApp`)](https://github.com/workbydivyanshu/Messages-FlutterApp)** ·
[Features](#features) ·
[Getting started](#getting-started) ·
[Privacy policy](PRIVACY.md)

---

## Preview

![iMsgs showcase: Inbox & Codes, Smart Money, and Conversation with 3s Undo Send](screenshots/showcase.png)

![iMsgs Settings: Clear to Tinted glass slider, Sage + Cream light and dark mode, alternate app icons](screenshots/settings_showcase.png)

<sub>All concept visuals above use synthetic demo data — zero personal contacts, numbers, or real SMS messages.</sub>

### Live Device Captures (Android 17, Redacted)

<table>
  <tr>
    <td align="center"><img src="screenshots/real_inbox_light.png" width="220" alt="Real Inbox Light Mode (Redacted)"><br><b>Inbox (Light)</b></td>
    <td align="center"><img src="screenshots/real_inbox_dark.png" width="220" alt="Real Inbox Dark Mode (Redacted)"><br><b>Inbox (Dark)</b></td>
    <td align="center"><img src="screenshots/real_menu_light.png" width="220" alt="Real In-Window Glasmio Menu (Redacted)"><br><b>In-Window Menu</b></td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/real_conversation_light.png" width="220" alt="Real Conversation Light Mode (Redacted)"><br><b>Conversation (Light)</b></td>
    <td align="center"><img src="screenshots/real_settings_light.png" width="220" alt="Real Settings Light Mode"><br><b>Settings (Light)</b></td>
    <td align="center"><img src="screenshots/real_settings_dark.png" width="220" alt="Real Settings Dark Mode"><br><b>Settings (Dark)</b></td>
  </tr>
</table>

<sub>Captured on Android 17 (CPH2745). All names, phone numbers, sender IDs, and message contents are triple-pass blurred for privacy.</sub>

---

## Features

All features below live in the native Android app under `native/`.

**Glass & Design**
- **Glasmio-only Liquid Glass chrome** — Real `LayerBackdrop` blur, refraction, `Highlight.Default` specular rims, inner shadows, and outer shadows across the floating dock, top action pills, conversation header/composer, and in-window menus (zero cross-window ghost bleed).
- **Dynamic Clear ↔ Tinted control** — Smooth slider adjusting blur radius, refraction depth, and surface tint live.
- **Sage + Cream Light & Dark Mode** — System / Light / Dark switcher with WCAG-checked contrast, `Google Sans Flex`, and `tabular-nums` alignment.
- **Alternate launcher icons** — Choose between **Sage**, **Obsidian**, **Glass**, and **Mint** inside Settings.
- **Flexible layouts & accessibility** — Portrait toolbar (`Compact`, `Bottom`, `Top`), landscape layout (`Compact`, `Bottom`, `Top`, `Vertical tabs`), landscape sidebar toggle, and **Reduce motion** mode.

**Messaging**
- **Full Default SMS App** — Prompts with a Glasmio modal on launch until granted, with a persistent banner when declined for the session and live `ON_RESUME` refresh.
- **3-second Undo Send** — Cancelable `"Sending in 3s…"` pill above the composer restores text and attachments on Undo; navigating away saves the unsent text back to your draft so nothing is dropped.
- **MMS photos** — Attach up to 3 images through Android's system photo picker (zero storage permission needed).
- **Drafts, delivery reports & search** — Per-thread drafts, optional delivery reports, and fast search across names, numbers, and message bodies.
- **Share & copy** — Copy phone numbers and share message text to other apps directly from a conversation.

**Smart Inbox (100% On-Device)**
- **Money tab** — Segmented **Day / Week / Month** summary card showing **Received**, **Spent**, **Net**, and transaction count with exact Indian lakh/crore INR grouping (`₹1,25,000.50`). Hardened parser ignores promotional senders (`-P`), offer prefixes, `"OTP sent"`, and `Avl Bal:` lines, picking the amount closest to the debit/credit verb.
- **Codes tab & Inbox strip** — Extracts active OTP codes with service name and expiry countdown; one tap copies the code.
- **Unread tab** — Dedicated tab with live badge count on the floating dock.
- **Organising** — Pin conversations to the top, Archive, Mute, Mark read/unread, Report spam, and Delete.

**Notifications & Safety**
- **Inline Quick Reply**, **one-tap Copy OTP**, and **async Mark Read** (`goAsync()` off the main thread).
- **Active-conversation suppression** — Never pings you with a banner for the thread you already have open.
- **Promotional & silenced filtering** — DLT promotional IDs ending in `-P`, muted threads, and spam threads stay quiet.
- **System block list** — Manages blocked numbers through Android's shared block list.
- **Scam link warnings** — Flags phishing-style links (throwaway TLDs, raw IP URLs, fake KYC/parcel/prize lures) from unknown senders; saved contacts are never flagged.

**Quik-Inspired Performance & Local Storage**
- `180ms` debounced `ContentObserver` + `Mutex`-guarded SMS sync so bulk updates never hammer `Dispatchers.IO`.
- Dynamic `onSizeChanged` floating composer clearance so the newest bubble never hides behind multi-line drafts, attachments, or Undo Send.
- Memoized Money tab aggregation hoisted above `LazyColumn`.
- `BubbleUtils` 5-minute same-sender grouping helper and `BackupHelper` local JSON export/import.

---

## Architecture

```mermaid
graph TD
    App([iMsgs]) --> Screens
    App --> Glass
    App --> Data

    subgraph Glass [ui/glass + ui/theme]
        Glasmio[Glasmio LayerBackdrop + GlasmioTheme]
        Controls[Dock, pills, in-window menus]
    end

    subgraph Screens [ui/screens]
        Inbox[InboxShell + Money tab]
        Conversation[Conversation + Undo Send]
        Onboarding[Onboarding + Default SMS Prompt]
        Settings[Settings + Clear-to-Tinted]
    end

    subgraph Data [data + receivers]
        Repo[MessagesRepository + Mutex + debounce]
        Parsers[Parsers: OTP, INR Money, Scam]
        Backup[BackupHelper JSON export/import]
        Receivers[SMS/MMS, QuickReply, MarkRead, ActiveConvo]
    end
```

### Folder structure
- `native/app/src/main/java/com/msgs/ndev/app/ui/glass/`: Glasmio `LayerBackdrop` pipeline, `GlassChrome`, and in-window `LiquidControls`.
- `native/app/src/main/java/com/msgs/ndev/app/ui/theme/`: Sage + Cream light/dark tokens inside `GlasmioTheme`.
- `native/app/src/main/java/com/msgs/ndev/app/ui/screens/`: `InboxShell`, `ConversationScreen`, `OnboardingScreens`, `SettingsScreen`, `BubbleUtils`.
- `native/app/src/main/java/com/msgs/ndev/app/data/`: `MessagesRepository`, `Parsers`, `SettingsStore`, `BackupHelper`, `Models`.
- `native/app/src/test/java/com/msgs/ndev/app/`: JUnit tests for `Parsers`, `ActiveConversationManager`, WCAG contrast, and icon alias logic.

---

## Tech stack

- **UI:** Native **Kotlin 2.4** + **Jetpack Compose** (Compose BOM `2026.09.00`)
- **Glass engine:** [Glasmio](https://github.com/NEORUAA/Glasmio) (`glasmio-ui:0.1.7`, SF Symbols icon pack excluded)
- **Serialization:** `kotlinx.serialization` JSON (local backup & thread preferences)
- **Android build:** Gradle 9.8.2, AGP 9.4.1, JDK 21, `compileSdk 37.1`, `minSdk 26`, `targetSdk 36`

---

## Getting started

### Prerequisites
- JDK 21
- Android SDK (API 37.1) and an Android device or emulator

### Build, test, and run

1. Clone the repository:
   ```bash
   git clone https://github.com/workbydivyanshu/Messages-FlutterApp.git
   cd Messages-FlutterApp/native
   ```

2. Run unit tests and assemble the debug APK:
   ```bash
   ./gradlew :app:testDebugUnitTest :app:assembleDebug
   ```

3. Install on a connected device:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## Permissions and privacy

All message processing, OTP extraction, INR transaction parsing, and scam warnings run strictly on-device with `android:allowBackup="false"`.

- **SMS / MMS:** read, receive, and send messages.
- **Contacts:** show contact names and photos from your local address book.
- **Notifications:** alert you to new messages with Quick Reply, Copy OTP, and async Mark Read (suppressed for the active conversation).
- **Default SMS app:** prompted on launch until granted, with a persistent banner when declined for the session.

---

## Credits

- Glass optics powered by [Glasmio](https://github.com/NEORUAA/Glasmio) (Apache 2.0).
- Sync, composer, and notification patterns inspired by [Quik](https://github.com/octoshrimpy/quik) (GPL-3.0).
- Forked from [Najeer-k11/Messages-FlutterApp](https://github.com/Najeer-k11/Messages-FlutterApp).
- [Google Sans Flex](https://fonts.google.com/specimen/Google+Sans+Flex), SIL Open Font License 1.1. See [`licenses/OFL-1.1.txt`](licenses/OFL-1.1.txt).

---

## License

See the [LICENSE](LICENSE) file for details.

---

Maintained by [Divyanshu](https://github.com/workbydivyanshu).
