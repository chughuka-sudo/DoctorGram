# DoctorGram: build an APK without a computer

The [DoctorGram APK workflow](.github/workflows/android-build.yml) builds Android ARM64
Debug APKs using GitHub Actions. The default source is the modified
`codex/doctorgram-motion` branch, not the upstream-like `main` branch.
It checks out the selected branch and recursive Git submodules.

## Download an APK from your phone

1. Merge the reviewed workflow PR into `main` (the default branch).
2. Open [Actions](https://github.com/chughuka-sudo/DoctorGram/actions) in your browser.
3. Choose **DoctorGram APK** → **Run workflow**. Keep the workflow branch on `main`.
4. Choose the source branch (default: `codex/doctorgram-motion`), edition and mode:
   - **lite**: no Python runtime/plugins, recommended for the first build.
   - **full**: includes the Python runtime and plugin SDK.
   - **both**: builds two separate APKs, one after the other.
   - **smoke**: compiles/signs an APK using intentionally invalid Telegram API credentials
     and a temporary signing key. It is not suitable for logging into Telegram.
   - **test**: uses your Telegram API credentials and a generated temporary signing key.
     Install fresh; a different key is generated for each job and subsequent runs cannot
     update the installed APK in place.
   - **signed**: uses your Telegram API credentials and your own persistent signing key,
     appropriate for testing upgrades signed by the same key.
5. Press **Run workflow**, wait for the build to pass, then open the run's **Artifacts**.
   Download and extract the ZIP on Android. The artifact contains a signed APK with the
   edition, mode and source commit in its filename. Do not install smoke builds for login.

The initial workflow commit starts one Lite smoke build from the Codex source branch
without using repository secrets.

## Configure Telegram credentials (test or signed)

Get your own application's API ID and hash at https://my.telegram.org/apps.
Open [Repository settings → Actions secrets](https://github.com/chughuka-sudo/DoctorGram/settings/secrets/actions)
and create the following **repository secrets**:

| Secret | Value |
|---|---|
| TELEGRAM_APP_ID | Numeric Telegram application API ID |
| TELEGRAM_APP_HASH | Telegram application API hash (32 hex characters, no quotes) |
| MAPS_V2_API | Optional Google Maps Android API key |

No passwords, key files, or secret values should be committed to this public repository.
Application API credentials are compiled into the resulting APK and can be extracted from
it. GitHub Actions secrets protect them in source/logs, not in a distributed APK.
Use your own Firebase configuration if you later change the app package or need your
own Firebase services. The current workflow preserves the existing source package and
branding rather than changing app identity.

## Configure signing for consistent updates (signed mode only)

Generate or reuse a dedicated Android signing keystore privately (do not reuse someone
else's key). Keep a secure backup, as the same signing key is needed for updates.
Add these additional repository secrets:

| Secret | Value |
|---|---|
| ANDROID_KEYSTORE_BASE64 | Base64 encoding of your complete JKS or PKCS12 keystore (not a filename) |
| ANDROID_KEYSTORE_PASSWORD | Keystore password |
| ANDROID_KEY_ALIAS | Private-key alias |
| ANDROID_KEY_PASSWORD | Private-key password |

On a machine with Java's keytool, for example:

```bash
keytool -genkeypair -storetype JKS -keystore doctorgram.jks -alias doctorgram -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 doctorgram.jks
```

Enter the resulting base64 text directly into GitHub Secrets, not in a commit, chat or
issue. The workflow reconstructs the keystore and API_KEYS during the run, uploads
only the APK, then removes the temporary files. Test/smoke signing is ephemeral and
should not be used for distributed updates.

## Build configuration

The workflow uses Java 17, Android SDK 37, build-tools 36.0.0, NDK 29.0.14206865,
a compatible Android SDK CMake 4.x package, and Python 3.11 for Full. It invokes the
repository Gradle wrapper (9.9.4 at the time of writing) and existing tasks:

```bash
./gradlew :TMessagesProj:assembleLiteArm64Debug
./gradlew :TMessagesProj:assembleFullArm64Debug
```

A successful run verifies the APK signature before uploading it. These are Debug
variants, not production release builds. The project is large; the first build can take
a significant amount of time. If compilation fails, open the failed step in Actions
and review the first actual error. A full build also depends on the availability of
external Python dependencies and Android native submodules.
