# DoctorGram identity

DoctorGram is an independent fork of [AyuGram](https://github.com/AyuGram/AyuGram4A) and [exteraGram](https://github.com/exteraSquad/exteraGram). Original credits and licensing are preserved.

- Default Android application ID: `com.doctorgram.app`, matching the previous DrGram project and distinct from AyuGram's `com.radolyn.ayugram`.
- Launcher name: DoctorGram. New teal chat/medical-cross vector icon, adaptive and monochrome variants. The in-app default icon and Android 12+ splash use it as well.
- The existing public DrGram Firebase Android configuration covers the DoctorGram default and .web application IDs. Verify ownership and signing fingerprints before a public release; do not reuse unrelated upstream Firebase projects.
- The existing source namespace remains unchanged intentionally; runtime package/manifest authorities follow the Android application ID. Full and Lite are editions of the same app; replacing one with the other requires the same signing key. An older DrGram install with a different signature may need uninstalling, but AyuGram does not.
- Telegram API credentials are still injected from the build environment. Smoke APKs are not login-capable. Public release builds should use developer-owned API credentials and a stable, securely backed-up signing key.
