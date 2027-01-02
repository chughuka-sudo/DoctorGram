# DoctorGram

DoctorGram is an independent Android client based on [AyuGram](https://github.com/AyuGram/AyuGram4A)
and [exteraGram](https://github.com/exteraSquad/exteraGram).

## Quick actions and motion

- Tap the sparkle beside **Compose** to search, open Saved Messages, view archived chats when available, or open Downloads.
- In a regular chat, scroll up until the down arrow appears. The sparkle above it opens search, the date picker, and a shortcut to the beginning. It makes room for unread counters when two or more need attention.
- Swipe between tabs to move the light along the navigation bar. Opening a chat briefly lights up its avatar.

**AyuGram Preferences → Customization** has separate switches for **Quick actions** and **DoctorGram effects**.
The buttons work without animation on low-end devices, in power saving mode, and when animations are disabled.

## Upstream AyuGram resources

<p align="center">
  <a href="https://t.me/AyuGram"><img src="https://img.shields.io/badge/Channel-Telegram-blue.svg" alt="Channel"></a>
  <a href="https://t.me/ayugramchat"><img src="https://img.shields.io/badge/Chat-Telegram-blue.svg" alt="Chat"></a>
  <a href="https://t.me/ayugramreleases"><img src="https://img.shields.io/badge/Download-Telegram-blue.svg" alt="Download"></a>
  <a href="https://crowdin.com/project/ayugram"><img src="https://img.shields.io/badge/Translate-Crowdin-green.svg" alt="Crowdin"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-orange.svg" alt="License"></a>
</p>

### Features inherited from AyuGram

- Ghost Mode
- Saves deleted messages & keeps messages' history
- Saves message read date
- Saves last seen online
- Message filters
- Local Telegram Premium
- Disables ads

Upstream AyuGram releases are published in [@ayugramreleases](https://t.me/ayugramreleases).

## Editions

| Flavor | What is inside                                              | ABIs                                  |
|--------|-------------------------------------------------------------|---------------------------------------|
| `full` | Everything, including the Python runtime and plugins        | `armeabi-v7a`, `arm64-v8a`            |
| `lite` | The same client without Python, plugins and method hooking  | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |

The second flavor dimension picks the ABI: `armv7`, `arm64`, `x86`, `x64`, or `afat` for a universal
ARM build. `beta` is a universal ARM build with beta naming.

## Building

### Requirements

- Android Studio with support for Android Gradle Plugin 9.5, or just JDK 17 and the command line
- Android SDK 37 and NDK 29.0.14206865
- Python 3.11 for the `full` flavor, on `PATH` as `python3.11` or set as `python.build` in
  `local.properties`

### Steps

1. Clone the repository with its submodules:
   ```bash
   git clone --recursive --shallow-submodules https://github.com/chughuka-sudo/DoctorGram.git
   ```
   If you cloned without `--recursive`:
   ```bash
   git submodule update --init --recursive --depth=1
   ```
2. Create a file named `API_KEYS` in the repository root:
   ```
   APP_ID = 4
   APP_HASH = "014b35b6184100b085b0d0572f9b5103"
   MAPS_V2_API = your-google-maps-key

   SIGNING_KEY_PASSWORD = key-password
   SIGNING_KEY_ALIAS = key-alias
   SIGNING_KEY_STORE_PASSWORD = keystore-password
   ```
   Get Maps key in the [Google Cloud console](https://console.cloud.google.com/google/maps-apis/credentials).
3. [Generate a signing key](https://developer.android.com/studio/publish/app-signing#generate-key)
   and save the keystore as `TMessagesProj/config/exteraGram.jks`. Debug builds are signed with it
   too.
4. Build:
   ```bash
   ./gradlew :TMessagesProj:assembleFullArm64Debug
   ```
   The APK appears in `TMessagesProj/build/outputs/apk/`. Other variants follow the same pattern:
   `assembleLiteArm64Release`, `assembleFullAfatRelease`, `assembleFullBetaDebug`.

A `full` build compiles the plugins SDK from `plugins-pysdk/`.

The plugin analyzer is a separate closed-source component. It is neither part of this repository nor
bundled in the APK: the app offers to download it from the update channel and works without it.

### Quick actions tests

Run the panel tests on Robolectric with Android 15 after setting up the project.

```bash
./gradlew :TMessagesProj:testLiteArm64DebugUnitTest --tests org.telegram.ui.DoctorGramActionPanelTest
```

## Translations

[![Crowdin](https://badges.crowdin.net/ayugram/localized.svg)](https://crowdin.com/project/ayugram)
[![Crowdin](https://badges.crowdin.net/exteralocales/localized.svg)](https://crowdin.com/project/exteralocales)

We have our own **[Crowdin](https://crowdin.com/project/ayugram)**.

But since **AyuGram** is based on **exteraGram**, also join their project
at **[Crowdin](https://crowdin.com/project/exteralocales)**!

## Thanks

- **[exteraGram](https://github.com/exteraSquad/exteraGram)**
- [Telegraher](https://github.com/nikitasius/Telegraher) for the idea
- [Mercurygram](https://github.com/Mercurygram/Mercurygram) for keep alive service fixes

## License

[GNU General Public License v3.0 or later](LICENSE), with [additional terms](ADDITIONAL_TERMS.md)
about attribution and the use of the AyuGram and exteraGram names and logos.
