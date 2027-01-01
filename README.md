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
    App([Messages]) --> Features
    App --> UI
    Features --> Services

    subgraph UI [lib/ui: design system]
        Theme[Theme, typography, palettes]
        Components[Components, dock, shapes, motion]
    end

    subgraph Features [lib/features]
        Inbox[Inbox: shell, tabs, BLoC]
        Conversation[Conversation and composer]
        Compose[New message]
        Search[Search]
        Settings[Settings]
    end

    subgraph Services [lib/services]
        SmsRepo[SmsRepository]
        Classifier[MessageClassifier / OtpParser / ScamDetector]
        Wallpaper[Wallpaper colours]
        Isar[(Isar local DB)]
    end

    SmsRepo --> Isar
    SmsRepo -- method channel --> Native
    Wallpaper -- method channel --> Native

    subgraph Native [android: Kotlin]
        Provider[SMS/MMS provider sync]
        Mms[MMS PDU encode/decode, send, download]
        Receivers[SMS/MMS receivers, notifications]
        Block[Block list, muted conversations]
        Colors[Material You colours]
    end
```

### Folder structure
- `lib/ui/`: the Material 3 Expressive design system (theme, typography, palettes, shapes,
  motion, glass, dock and shared components).
- `lib/features/`: screens and widgets, one folder per feature.
- `lib/services/`: the SMS repository, Isar models, message classification and wallpaper colours.
- `android/app/src/main/kotlin/`: SMS/MMS provider access, the MMS encoder and decoder,
  broadcast receivers and the Material You colour reader.
- `test/`: unit tests for the parsers, scam detection and colour-scheme building.

---

## Tech stack

- **UI:** [Flutter](https://flutter.dev) 3.50 with [`material_ui`](https://pub.dev/packages/material_ui)
- **State management:** [flutter_bloc](https://pub.dev/packages/flutter_bloc) and [provider](https://pub.dev/packages/provider)
- **Local database:** [Isar Community](https://pub.dev/packages/isar_community)
- **Colour:** [material_color_utilities](https://pub.dev/packages/material_color_utilities) with a native Material You bridge
- **Android build:** Gradle 9.5, Android Gradle Plugin 9.3, Kotlin 2.4, JDK 21 (targets Java 17)

---

## Getting started

### Prerequisites
- Flutter SDK 3.50 or newer
- JDK 21 or newer (Android lint fails on JDK 17)
- Android SDK, and an Android device or emulator

### Install and run

1. Clone the repository:
   ```bash
   git clone https://github.com/Najeer-k11/Messages-FlutterApp.git
   cd Messages-FlutterApp
   ```

2. Install dependencies:
   ```bash
   flutter pub get
   ```

3. Generate the Isar database code:
   ```bash
   dart run build_runner build --delete-conflicting-outputs
   ```

4. Run the app:
   ```bash
   flutter run
   ```

5. Run the tests:
   ```bash
   flutter test
   ```

> MMS needs a SIM with mobile data and MMS enabled by the carrier. Emulators can send and
> receive SMS but not MMS.

---

## Permissions and privacy

All message processing, classification and parsing happens on the device. No message content
or financial detail leaves it.

- **SMS:** read your messages, receive new ones and send replies.
- **Contacts:** show contact names instead of numbers, and pick recipients.
- **Notifications:** alert you to new messages, with quick reply and code copying.
- **Default SMS app (optional):** needed to receive messages in the background, store sent and
  received MMS, delete messages, block numbers and keep read state in sync with the system.

Scam detection, spam reports, mutes, pins and drafts are all stored on the device.

Photos are chosen through the system photo picker, so the app never needs storage access.

---

## Credits

- Design system adapted from [Expressive Clock](https://github.com/samuelbeckman/expressive-clock)
  by Samuel Beckman, itself based on Material Clock by Rayane Bouafia (MIT). See
  [`licenses/LICENSE-MIT-material-clock.txt`](licenses/LICENSE-MIT-material-clock.txt).
- [Google Sans Flex](https://fonts.google.com/specimen/Google+Sans+Flex), SIL Open Font License 1.1.
  See [`licenses/OFL-1.1.txt`](licenses/OFL-1.1.txt).

---

## License

See the [LICENSE](LICENSE) file for details.

---

Made by [Najeer](https://github.com/Najeer-k11).
