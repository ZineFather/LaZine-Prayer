# LaZine Prayer 5.1.9 — Update notification test

- Background release check using GitHub Releases API, scheduled every 12 hours with a 12-hour initial delay.
- One notification per newly detected version; tapping opens Update Center. Manual check remains available.
- Global Mute Adhan setting suppresses playback while keeping prayer alerts.
- Light Mode palette and contrast refinement.
- APK download flow remains user-confirmed through Android's package installer.

## Test plan
1. Install 5.1.9 and allow notifications.
2. Publish a newer release after installation.
3. Leave the app installed and connected to the internet for at least 12 hours.
4. Confirm a single new-version notification appears.
5. Tap it, open Update Center, check latest release and download the matching APK.
6. Confirm DownloadManager completes and Android's installer opens from the completion notification.

WorkManager timing is best-effort and may be delayed by Android battery optimization, Doze, network constraints, or notification permission state. This is not a guaranteed exact 12-hour alarm.
