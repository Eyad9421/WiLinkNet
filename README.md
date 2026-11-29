# WiLink Net 1.2.0

Terminal-themed WiFi scanner / WPS PIN deriver / net attack tool for Android.

- Scan, vendor lookup, WPS flag, crackability score: no root
- WPS PIN derivation from BSSID: no root
- PIN push to supplicant + sequential brute force: root
- Ping / SYN flood: no root
- Deauth flood: root + monitor-mode iface

## Build

    gradlew assembleRelease

APK lands in app/build/outputs/apk/release/