# LaZine Prayer 5.1.7

## Guided update installation
- After DownloadManager completes the matching Modern or Legacy APK, the app posts an **Install update** notification.
- Tapping it opens Android's package installer using the downloaded content URI.
- On Android 8+, the app routes the user to the per-source install permission screen when needed, then resumes the installer after returning.
- Android still displays its standard confirmation UI; ordinary apps cannot silently replace themselves.

## Home-screen widgets
- Redesigned the full schedule, compact, next-prayer, and Ramadan widget layouts with a consistent navy gradient surface, subtle border, and improved typography/spacing.
- Existing widget IDs and provider classes are preserved so existing placements should remain associated.

## Reminders
- Adhkar notifications now run at 07:00, 11:00, 15:00, and 19:00 local device time.
- Midday reminders open a separate daytime dhikr list rather than morning wording.
- Added independent settings switches for Friday and Hijri/seasonal reminders.
- Ramadan Suhoor/Iftar controls and existing prayer notification modes remain.

## Compatibility and preservation
- Modern and Android 7 Legacy package IDs are unchanged.
- Stable signing certificate remains unchanged.
- Offline prayer calculations, prayer alarms, backup/restore, and release update channel remain.
