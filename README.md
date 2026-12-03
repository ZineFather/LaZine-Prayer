# LaZine Prayer

LaZine Prayer is a free, open-source prayer-times app built around offline use, clear controls, and user privacy.

## Overview

- Prayer times calculated on-device; no internet connection is required for calculation.
- Arabic and English interface.
- Multiple calculation methods and Standard/Hanafi Asr settings.
- Full Adhan, short tone, notification, silent, and custom audio options.
- Prayer countdowns, widgets, daily adhkar, Friday reminders, and seasonal notifications.
- Ramadan Suhoor/Imsak and Iftar reminders.
- No advertisements, analytics, or tracking SDKs integrated into the app.

## Downloads

Get the latest APKs from [GitHub Releases](https://github.com/ZineFather/LaZine-Prayer/releases).

- **Modern:** Android 8.0+ (API 26+), package `com.zine.prayer`.
- **Android 7 Legacy:** Android 7.0–7.1 (API 24–25), package `com.zine.prayer.legacy`.

These are separate application variants. Install the variant matching your Android version; one cannot update or replace the other.

## Updates

Open the app's update section to check the latest GitHub Release. The app downloads the matching APK through Android Download Manager; installation is completed by Android's package installer after your confirmation.

## Support, feedback & bug reports

Use the [ZineROM Project support topic](https://t.me/ZineROMProject/9477) for:
- Bug reports and troubleshooting details.
- Suggestions for new features.
- Feedback about the app and its usability.
- Questions about releases and updates.

When reporting a bug, include your app version, Android version, device model, and clear steps to reproduce the issue. Do not post private information.

## Developer

**ZineFather — ZineROM Owner**

Operating Systems Developer | Custom ROM Developer | Software & Open-Source Projects.

Developing operating-system projects, custom ROMs, Android applications, and independent software tools.

- Telegram: [@ZineFather](https://t.me/ZineFather)
- Project support: [ZineROM Project topic](https://t.me/ZineROMProject/9477)
- Source code: [GitHub repository](https://github.com/ZineFather/LaZine-Prayer)

## Privacy & permissions

Prayer calculations and app settings are handled locally. The app does not integrate advertising, analytics, or tracking SDKs. Android notification and alarm-related permissions are used for reminders and scheduled prayer notifications. The app does not require location access; users select their city and settings manually.

Security scan screenshots document only the specific APKs that were scanned. A scan result is not a guarantee that every future build is risk-free. Users can review the source code and verify each release.

## Screenshots

### App interface
![LaZine Prayer home screen](Screenshots/Screenshot_20261123_010836.jpg)

### Notification permission
![Android notification permission prompt](Screenshots/Screenshot_20261123_025802_Permission%20controller.jpg)

### VirusTotal security scan
![VirusTotal scan report for the tested LaZine Prayer APK](Screenshots/Screenshot_20261123_032744_Chrome.jpg)

### Google Play Protect
![Google Play Protect scan result](Screenshots/Screenshot_20261123_031501_Google%20Play%20Store.jpg)

## Build from source

```bash
gradle :app:assembleLegacyDebug :app:assembleModernDebug
```

GitHub Actions builds both variants and publishes them together in GitHub Releases. Choose **Legacy** only for Android 7.0/7.1; choose **Modern** for Android 8.0 and newer.
