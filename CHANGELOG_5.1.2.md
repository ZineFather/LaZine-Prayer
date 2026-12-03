# LaZine Prayer 5.1.2

## Interface
- Removed the redundant settings shortcut from the app header.
- Split settings into General, Audio, Reminders, and App sections to avoid showing every option at once.

## Adhkar reminders
- Replaced the four-hour repeating reminder with three local daily alarms at 07:00, 12:00, and 20:00.
- Notifications open the relevant adhkar page directly.
- Alarms are rescheduled after device boot and when the user changes the reminder toggle.

## Ramadan
- Suhoor and Iftar switches default to off and remain unavailable outside Hijri Ramadan.
- Replaced the near-Ramadan one-off notification with a weekly approximate days-remaining notification.
- The countdown uses the device's estimated Hijri calendar; local moon sighting may differ.

## Preserved
- Existing package IDs and signing certificate.
- Prayer alarms, widgets, prayer calculation settings, local backup and restore, and offline-first behavior.

CI verification is required before distributing the APK. Physical-device testing remains separate.
