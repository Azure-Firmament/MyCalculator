# MyCalculator build verification

- Native Android project: Kotlin + Jetpack Compose
- minSdk: 26
- targetSdk: 35
- Build: `:app:assembleDebug`
- Result: successful
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- SHA-256: `1c86fea13e61ecfaf6dd15148a01c93589de1c21741ba8fa75f6e6160f48a506`

The sandbox did not provide an Android emulator or enabled Chromium capture surface, so the requested 412×915 and 360×800 side-by-side screenshot/diff set could not be generated in this environment. The project and APK are included for installation and visual verification on an emulator/device.

Known scope note: this implementation contains the native calculator shell and the four primary screens/interactions, but the full specification's advanced persistence, live network-rate repository, adaptive launcher icon, complete dialog/wheel flows, and exhaustive unit-test suite still require follow-up hardening before production release.
