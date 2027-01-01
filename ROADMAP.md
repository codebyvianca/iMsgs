# iMsgs Roadmap

Lean, solo-developer roadmap structured around Apple's product quality bars.

## Shipped

- **v2.0.0** — Flattened Kotlin/Compose repo (`minSdk 31`), Glasmio-only `LayerBackdrop` engine, Sage + Cream light/dark mode, in-window menus, every-launch Default SMS prompt, 3s Undo Send, Smart Money Day/Week/Month INR card, async Mark Read, active-conversation suppression, local JSON Export/Import, failed-message retry, Android CI.
- **v3.0.0** — Dual-SIM (`SubscriptionManager` + live composer switcher), durable Scheduled SMS queue + `BootReceiver`, built-in SQLite `LocalCacheDb`, auto-delete retention policy, blocked keywords filter, notification Delete action, `DefaultSmsChangedReceiver`, `PickContact` sharing, Hindi `values-hi` baseline, env-driven release signing, 20 passing unit tests.
- **v3.1.0** — Optional Biometric/PIN App Lock (`android.hardware.biometrics.BiometricPrompt`), Accessibility **Reduce transparency** toggle (wired through `GlasmioTheme` & `safariGlassSurface`), unified `iMsgs` branding + `stringResource(...)` wiring with expanded Hindi strings, tag-triggered release CI workflow.
- **v3.1.1 – v3.1.9** — Real tab back stack (`SectionBackStack`), hoisted navigation across Settings/Conversations, incoming & outgoing **Dual-SIM `SIM 1 / SIM 2` badges** (`sub_id`, `LocalCacheDb` v2), **long-press Send** + custom `DatePickerDialog`/`TimePickerDialog` + `+1h` reschedule, async SIM/schedule loading & noop SQLite write skip, complete `BackHandler` coverage across nested dialogs & Default SMS prompt, `48dp` switch target + TalkBack semantics, Indian bank/UPI parser hardening (mandates/declines/reversals), and `AnimatedContent` transitions + subtle haptic ticks.
- **v3.2.0** — Native Kotlin + Compose **in-app GitHub Releases self-updater** (`codebyvianca/iMsgs`, `ETag`/`If-None-Match` caching, numeric SemVer, session-only dismiss, Settings check row, `canRequestPackageInstalls` + `ON_RESUME` auto-resume, streaming download with live progress, FileProvider auto-install + old APK cleanup, animated Sage + Cream `ModalBottomSheet` with Markdown changelog) and **AES-256-GCM encrypted backup helper** (`CryptoBackup.kt`).

## Planned

### v3.3.0 — Everyday iMessage Feel
- Swipe-right to archive and swipe-left to delete in Inbox (with haptic ticks).
- Jump-to-message from search results (scroll + highlight).
- Passphrase UI wired to `CryptoBackup` (AES-256-GCM) — encrypted export, auto-detect on import.

### v3.4.0 — Quality
- Maestro E2E UI flows + unlocked dual-SIM/reboot test matrix.

### v4.0.0 — Smart On-Device Intelligence & Reach
- Merchant/category tagging (`Food`, `Bills`, `Shopping`, `Transfers`) and monthly spend trend inside Money tab (100% on-device).
- Optional local smart reply chips (device-supported API with regex/template fallback).
- Additional locales (`ta`, `te`, `bn`, `mr`, `es`, `fr`) + RTL layout QA.
- Production release keystore via GitHub Actions Secrets.
