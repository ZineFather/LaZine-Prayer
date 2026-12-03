# LaZine Prayer 5.1 — Product Specification

Status: Approved product direction; implementation has not started.
Base release: 5.0.1 (versionCode 30)
Target release: 5.1.0 (versionCode 31), subject to completed implementation and validation.

## Product purpose
LaZine Prayer remains a focused, offline-first prayer companion. Prayer times, the next prayer, and dependable local prayer alerts remain the primary experience. Secondary tools must not compete with the prayer schedule or make the app intimidating for first-time and older users.

## Product principles
1. Simple by default; advanced controls stay in Settings.
2. Arabic-first clarity, readable typography, large touch targets, and high contrast.
3. Core features work offline after setup.
4. Existing user settings and installed-app update compatibility must be preserved.
5. No account, Firebase, mandatory cloud sync, or recurring internet dependency.
6. Battery efficiency without silently disabling essential prayer alarms.
7. No feature may mark a prayer as completed automatically.

## Navigation and information architecture
- Home: city/date, next prayer and countdown, today's prayer timetable.
- Qibla: compass direction and bearing, with sensor accuracy/calibration guidance.
- Tools: lightweight adhkar and tasbih entry points.
- Settings: prayer calculation, city, adhan, notifications, appearance, accessibility, battery, backup/restore, language, and app updates.
- Prayer tracking is optional and must not dominate Home. It may be surfaced as a discreet card/entry point only when the user enables it.

## Home screen
- Keep prayer times and next-prayer countdown as the visual focus.
- Use clear labels and large, legible time values.
- Keep secondary tools out of the primary visual hierarchy.
- Preserve current prayer calculation and selected-city behavior.

## Visual system
- Adopt a consistent Material 3 / Material You component system.
- Provide Light, Dark, and Follow system appearance modes.
- Dynamic system colors may be offered where supported, with a stable accessible fallback palette.
- Maintain contrast and readable Arabic typography; do not rely on color or icons alone to communicate status.
- Add a user-controlled text-size/accessibility option and comfortably large touch targets.
- Avoid excessive glass effects, gradients, animation, and decorative clutter.

## First-run setup
Use a short, skippable setup flow:
1. Language.
2. City (manual selection; location permission is not required).
3. Prayer calculation convention and Asr preference, with sensible defaults.
4. Notification permission and exact-alarm explanation only when relevant.
5. Appearance preference.
After setup, open Home. Every choice remains editable in Settings. Do not repeatedly show setup after completion.

## Qibla
- Calculate the bearing locally from the selected city's coordinates and the Kaaba coordinates.
- Use device orientation sensors for compass presentation.
- Show numeric bearing and a clear direction indicator.
- Explain calibration when sensor accuracy is low; handle devices without a usable compass gracefully.
- Do not request location permission merely to show Qibla; use the selected city coordinates.
- Clearly distinguish geographic bearing from live sensor heading.

## Optional prayer tracking
- Disabled by default or introduced through a clear opt-in.
- User manually marks each prayer; never infer completion from elapsed time or alarms.
- Store entries locally with date and prayer identity.
- Allow correction/undo and provide a clear privacy explanation.
- Weekly summary is informational and encouraging: completed entries, recorded total, and comparison with the prior week where enough data exists.
- No guilt-based language, streak pressure, public sharing, or judgmental scoring.
- User can disable tracking and delete its local history.

## Adhkar and tasbih
- Keep adhkar as a secondary lightweight tool.
- Optional local morning/evening reminders with independent switches and quiet-hour controls where practical.
- No mandatory internet, account, or continuous background service.
- Keep existing seasonal and Ramadan reminders compatible.
- Avoid notification spam; default schedule and frequency must be conservative and configurable.

## Battery efficiency
- Audit periodic workers, widgets, timers, receivers, and alarm scheduling.
- Keep exact prayer alarms where permitted; use documented Android fallback behavior when permission is unavailable.
- Avoid a permanent foreground service except while audio playback genuinely requires it.
- Reduce unnecessary widget refreshes and background work.
- Optional Battery Saver mode may reduce decorative animation and nonessential refreshes, but must not silently turn off prayer alarms or user-enabled essential reminders.
- Explain Android system battery restrictions honestly; do not promise delivery that the OS cannot guarantee.

## Local backup and restore
- Export a versioned backup file through Android's Storage Access Framework.
- Include app preferences, city/calculation settings, offsets, adhan preferences, reminder settings, appearance/accessibility preferences, and optional prayer-tracking data.
- Include custom audio only when the URI/content can be safely exported; otherwise explain that the original audio file must remain available and preserve its URI setting only when valid.
- Validate schema/version and integrity before restore.
- Preview what will be restored and warn before replacing current settings.
- Never overwrite current data on a failed or invalid restore.
- No cloud upload or account required.

## Launcher and splash icon consistency
- Audit every launcher icon resource: legacy mipmap densities, adaptive icon, monochrome layer, foreground/background, round icon, and any flavor-specific resources.
- Audit Android 12+ splash-screen theme/window attributes and all legacy launch themes.
- Remove all references to the retired cross-shaped icon asset.
- Use one approved LaZine Prayer brand mark consistently for launcher and splash.
- Verify built APK resources for both Modern and Android 7 Legacy variants. A source-only inspection is not sufficient; visual device/emulator verification is required before claiming the splash issue is fixed.

## Compatibility and data safety
- Preserve application IDs: Modern `com.zine.prayer`; Legacy `com.zine.prayer.legacy`.
- Preserve signing certificate and monotonically increase versionCode.
- Keep Android 7 Legacy (API 24+) and Modern (API 26+) build flavors compiling.
- Any preference/database schema changes require safe migration and backward-compatible defaults.
- Preserve existing prayer alarms, widgets, Ramadan features, seasonal reminders, audio playback, and update flow.

## Implementation phases and acceptance criteria
### Phase 0 — Audit
- Inventory current Compose navigation, themes, resources, manifest, preferences, alarms, workers, widgets, and dependencies.
- Identify the exact old splash icon resource/theme reference before changing it.
- Record existing settings keys and migration constraints.

### Phase 1 — Design foundation
- Introduce centralized Material 3 color schemes and typography.
- Implement Light/Dark/System modes and accessible sizing.
- Rework navigation and Home hierarchy without changing prayer calculation behavior.
- Acceptance: Modern and Legacy compile; Home still displays correct prayer data and countdown.

### Phase 2 — Qibla
- Implement local bearing calculation and sensor-backed compass UI.
- Acceptance: bearing math is tested against known coordinates; missing/low-accuracy sensors have a safe fallback.

### Phase 3 — Optional tracking and summaries
- Add explicit opt-in, manual completion, undo/edit, local weekly summary, and delete controls.
- Acceptance: no automatic completion; data survives process restart and is excluded when tracking is off.

### Phase 4 — Adhkar and battery controls
- Integrate lightweight adhkar entry points and optional local reminders.
- Audit background work and add conservative Battery Saver behavior.
- Acceptance: prayer alarm scheduling remains unchanged unless user changes prayer settings; no redundant periodic work.

### Phase 5 — Backup and restore
- Implement versioned SAF export/import and validation.
- Acceptance: round-trip tests, corrupt-file rejection, old-version handling, and no destructive partial restore.

### Phase 6 — Icon/splash repair and release validation
- Unify all icon/splash resources and inspect generated APK contents.
- Build both flavors; verify package IDs, min SDK, signing fingerprint, ZIP integrity, and install/update metadata.
- Run automated tests and report device-only checks separately; do not claim physical testing unless performed.

## Release policy
5.1.0 is not ready to publish until all implemented features pass build and automated validation for both flavors. If a phase is incomplete, publish no misleading release notes and do not claim that feature is finished. Physical-device checks must be explicitly marked as not performed when unavailable.
