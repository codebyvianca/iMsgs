# iMsgs

![iMsgs: private SMS with Liquid Glass on Android](screenshots/banner.png)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Android_17-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Glasmio](https://img.shields.io/badge/Glass-Glasmio-4B6850?style=for-the-badge)](https://github.com/NEORUAA/Glasmio)
[![Privacy](https://img.shields.io/badge/Privacy-100%25_On--Device-3E6B47?style=for-the-badge)](PRIVACY.md)

**iMsgs** is a fast, private, Apple-inspired SMS & MMS app for Android built in native **Kotlin + Jetpack Compose** with real **Glasmio Liquid Glass** optics in a calm **Sage + Cream** light & dark palette.

Everything runs **100% on-device** — OTP extraction, bank/UPI Money summaries, scam detection, and local backups never leave your phone (`android:allowBackup="false"`).

**[Fork & Source (`workbydivyanshu/Messages-FlutterApp`)](https://github.com/workbydivyanshu/Messages-FlutterApp)** ·
[Privacy policy](PRIVACY.md)

---

## Highlights (Native Android — `native/`)

- **Glasmio Liquid Glass Chrome** — Real `LayerBackdrop` frosted blur, refraction, `Highlight.Default` specular rims, inner shadows, and dynamic **Clear ↔ Tinted** control across the floating dock, top pills, conversation header/composer, and in-window menus (zero cross-window ghost bleed).
- **Sage + Cream Light & Dark Mode** — Carefully tuned WCAG-compliant palette with custom typography and `tabular-nums` alignment.
- **Undo Send (3s)** — Cancelable `"Sending in 3s…"` pill right above the composer that restores both text and attachments on Undo and preserves drafts if you navigate away.
- **Smart Money Tab** — Segmented **Day / Week / Month** summary card with **Received**, **Spent**, **Net**, and exact Indian lakh/crore INR formatting (`₹1,25,000.50`). Hardened parser filters out promotional senders, offer prefixes, `"OTP sent"`, and balance lines.
- **Smart Codes & Safety** — Active OTP extraction with one-tap copy, phishing/scam warnings, and system block-list integration.
- **Production Notifications** — Inline **Quick Reply**, one-tap **Copy OTP**, async **Mark Read** (`goAsync()`), and **active-conversation suppression** so you never get pinged for the thread you're reading.
- **Quik-Inspired Performance** — `180ms` debounced `ContentObserver`, `Mutex`-guarded SMS sync, dynamic `onSizeChanged` floating composer clearance, `BubbleUtils` grouping, and `BackupHelper` local JSON export/import.
- **Every-Launch Default SMS Prompt** — Prompts with a Glasmio modal until granted, with a persistent banner when declined for the session and live `ON_RESUME` refresh.

---

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/inbox_light.png" width="240" alt="Inbox with active one-time codes"><br><b>Inbox and codes</b></td>
    <td align="center"><img src="screenshots/conversation_light.png" width="240" alt="Conversation with a photo message"><br><b>Conversation with photos</b></td>
    <td align="center"><img src="screenshots/money_light.png" width="240" alt="Money tab with bank transactions"><br><b>Money</b></td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/inbox_dark.png" width="240" alt="Inbox in dark mode"><br><b>Dark mode</b></td>
    <td align="center"><img src="screenshots/conversation_dark.png" width="240" alt="Conversation in dark mode"><br><b>Conversation, dark</b></td>
    <td align="center"><img src="screenshots/settings_light.png" width="240" alt="Settings with theme and colour options"><br><b>Settings</b></td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/compose_light.png" width="240" alt="New message sheet with contacts"><br><b>New message</b></td>
    <td align="center"><img src="screenshots/search_light.png" width="240" alt="Search across all messages"><br><b>Search</b></td>
    <td align="center"><img src="screenshots/welcome_light.png" width="240" alt="First-run welcome screen"><br><b>Welcome</b></td>
  </tr>
</table>

---

## Features

**Messaging**
- Full SMS client that can be set as the default SMS app, with conversation history, read state
  and multi-select.
- MMS: attach up to three photos from the system photo picker. Images are compressed to your
  carrier's size limit. Incoming MMS are downloaded and stored when Messages is the default app.
- Attach a contact from the system contact picker; it is sent as a plain-text name and number,
  which every phone can read.
- Drafts: unsent text is kept per conversation and shown as "Draft" in the inbox.
- Delivery state on outgoing messages ("Sending", "Not sent", "Delivered"). Delivery reports can
  be turned off in Settings.
- Notifications with inline quick reply and a one-tap "Copy OTP" action. A conversation's
  notification clears when you read it.
- Search across sender names, numbers and every message body.

**Organising conversations**
- **Pin** conversations to the top of the inbox.
- **Archive** conversations to hide them without deleting; a new message brings one back unless
  it is muted.
- **Mute** a conversation to stop its notifications.
- **Swipe actions:** swipe right to archive, swipe left to delete.
- Archived and Spam folders, reached from the button next to Settings.

**Safety**
- **Block numbers** using Android's system block list, shared with the Phone app, so blocked
  senders can't text or call. Blocked conversations leave the inbox and come back if you
  unblock. Manage the list in Settings → Blocked numbers.
- **Report spam** to move a conversation to the Spam folder, where it never notifies.
- **Scam warnings:** messages with phishing-style links (throwaway domains, IP addresses,
  look-alike domains) or fake KYC, parcel and prize texts with links from unknown numbers are
  flagged, and opening their links asks for confirmation. Saved contacts are never flagged.
- **Share contact:** send a conversation's name and number to another app.

**Smart inbox (all on-device)**
- **Codes:** active one-time passwords appear at the top of the inbox with the service name and
  time remaining, and disappear when they expire. Tap a code to copy it.
- **Money:** amounts, debits, credits and account endings are extracted from bank texts.
- **Unread:** a dedicated tab, with a count badge on the dock.
- Promotional senders (DLT IDs ending in `-P`) are kept out of notifications.

**Design**
- Material 3 Expressive: Google Sans Flex with optical sizing, expressive shapes, spring motion,
  and a floating glass navigation dock.
- Wallpaper colours on Android 12+, read natively from the system (exact system colour roles on
  Android 14+), or one of nine preset palettes.
- Light, dark and pure-black (OLED) themes, edge to edge.

---

## Architecture

The app follows a feature-driven structure, with a shared design system and a native Android
layer for everything the SMS and MMS providers require.

```mermaid
graph TD
    App([iMsgs]) --> Screens
    App --> Glass
    App --> Data

    subgraph Glass [ui/glass + ui/theme]
        Glasmio[Glasmio LayerBackdrop + Theme]
        Controls[In-window menus, dock, pills]
    end

    subgraph Screens [ui/screens]
        Inbox[InboxShell + Money tab]
        Conversation[Conversation + Undo Send]
        Onboarding[Onboarding + Default SMS Prompt]
        Settings[Settings + Clear ↔ Tinted]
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
- **Serialization:** `kotlinx.serialization` JSON (local backup & thread prefs)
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
