# Releasing iMsgs

## Production signing (GitHub Actions)

Local release builds fall back to the debug key when signing env vars are absent
(`app/build.gradle.kts`, `signingConfigs`). For a properly signed public release,
configure GitHub repository secrets — **never commit a keystore or passwords**.

### 1. Generate an upload keystore (once, keep it safe forever)

```bash
keytool -genkeypair -v \
  -keystore release.jks \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -alias imsgs-release
```

### 2. Add these repository secrets (Settings → Secrets and variables → Actions)

| Secret | Value |
|---|---|
| `IMSG_KEYSTORE_BASE64` | `base64 -w0 release.jks` output |
| `IMSG_KEYSTORE_PASSWORD` | keystore password |
| `IMSG_KEY_ALIAS` | `imsgs-release` |
| `IMSG_KEY_PASSWORD` | key password |

The workflow (`.github/workflows/android.yml`) decodes `IMSG_KEYSTORE_BASE64`
into `$RUNNER_TEMP/release.jks`, exports `IMSG_KEYSTORE_PATH` plus the three
password variables, builds `:app:assembleRelease`, deletes the decoded keystore,
and attaches `iMsgs-<version>.apk` to the GitHub Release. Without the secrets,
the same job still runs and produces a debug-signed APK (fallback in Gradle).

### 3. Cut a release

1. Bump `versionCode` / `versionName` in `app/build.gradle.kts`.
2. `./gradlew :app:testDebugUnitTest :app:assembleRelease` locally — must be green.
3. Commit, then tag and push: `git tag -a vX.Y.Z -m "..." && git push origin main vX.Y.Z`.
4. CI builds, signs (if secrets configured), and publishes the GitHub Release automatically.

### Never commit

- `*.jks` / `*.keystore` files, passwords, or base64 keystore blobs.
- Local signing properties (`keystore.properties` if ever introduced).

Losing the upload key means losing the ability to update existing installs —
back up `release.jks` and its passwords in a password manager.
