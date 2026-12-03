# LaZine Prayer 5.1.1

## Implemented in this build
- Light, dark, and system appearance modes, persisted locally.
- Local JSON backup and restore for application preferences and prayer-tracking records through Android's document picker.
- Live Qibla arrow rotation based on the device compass heading.

## Preserved
- Existing prayer-time calculations, alarms, Adhan playback, widgets, Ramadan reminders, and update flow.
- Existing application IDs and stable signing-certificate requirement.

## Verification
- GitHub Actions must compile both Modern and Android 7 Legacy variants and verify APK archive integrity, alignment, package IDs, and the pinned signing certificate.
- Physical compass behavior and on-device visual behavior still require device testing.
