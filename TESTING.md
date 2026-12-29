# Nightstand device testing

The manual checklist for the Samsung Galaxy S26 Ultra (SM-S948B, serial `<device serial>`, 1080x2340 portrait). It is run first against the debug build and finally against the signed release. Every row needs a passing Result against the release APK before v1 is done.

Items marked **[hands-on]** need the phone physically handled (moved, unlocked, looked at in a dark room). Everything else can be driven over adb with the phone plugged in over USB, which also keeps it charging.

Until the real wording is confirmed on the phone, the One UI menu path is the provisional "Settings > Display > Screen saver" and the start option is the provisional "While charging". Update both here once confirmed.

## Build and install

### Debug build

```powershell
.\gradlew.bat installDebug
adb shell am start -n dev.lewisscoging.nightstand/.MainActivity
```

### Signed release build

1. The owner creates a keystore outside the repo with the JDK's `keytool` and writes the gitignored `keystore.properties` at the repo root (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Without that file `assembleRelease` produces an unsigned APK.
2. Build and check the signature:

   ```powershell
   .\gradlew.bat assembleRelease
   & "$env:ANDROID_HOME\build-tools\37.0.0\apksigner.bat" verify --print-certs app\build\outputs\apk\release\app-release.apk
   ```

3. The debug and release builds have different signatures. Uninstall the debug build first (its settings are lost), then install the release:

   ```powershell
   adb uninstall dev.lewisscoging.nightstand
   adb install app\build\outputs\apk\release\app-release.apk
   ```

### Smoke script

`.\scripts\device-smoke.ps1` installs the debug build, selects and enables the dream through `adb shell settings put secure ...`, starts the dream, taps the screen centre, saves a screenshot to `build\smoke\smoke-<timestamp>.png` and exits the dream with the power key. `.\scripts\device-smoke.ps1 -WhatIf` prints the commands without touching adb.

### Useful adb commands

| Purpose | Command |
|---|---|
| Start the dream now | `adb shell cmd dreams start` (fallback `adb shell am start -n com.android.systemui/.Somnambulator`; note here which one works) |
| Tap the screen centre | `adb shell input tap 540 1170` |
| Exit the dream | `adb shell input keyevent KEYCODE_POWER` |
| Screenshot | `adb shell screencap -p /sdcard/ns.png` then `adb pull /sdcard/ns.png <local path>` (don't redirect `adb exec-out` in PowerShell 5.1) |
| App process id | `adb shell pidof dev.lewisscoging.nightstand` |
| Light / dark mode | `adb shell cmd uimode night no` / `adb shell cmd uimode night yes` |

## Checklist

Fill in Result (`Pass` / `Fail`), Date and Notes as each item is run. Note which build (debug or release) was tested.

### Setup

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 1.1 | Open the launcher. | A "Nightstand" icon (amber crescent and star) is listed; the themed-icon mode shows the monochrome layer. | | | |
| 1.2 | Open Nightstand from the launcher. | The top banner says whether Nightstand is the screen saver. It has a button to the screen saver settings only when something is left to do, and "Version" at the bottom shows the build and, when tapped, the setup check. | | | |
| 1.3 | Tap "Open screen saver settings" on the card. | The One UI screen saver page opens (or Display settings if that page is missing). | | | |
| 1.4 | **[hands-on]** Follow the menu path on the screen saver page, select Nightstand, and set it to start "While charging". | Nightstand is listed and can be selected; the option saves. | | | |
| 1.5 | **[hands-on]** Tap the gear icon next to Nightstand on the screen saver page. | The Nightstand settings screen opens. | | | |

### Activation

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 2.1 | Plug in the charger, leave the phone untouched, wait for the system screen timeout. | The dream starts after the timeout (not on plug-in), showing the background only, with no clock. | | | |
| 2.1a | **[hands-on]** Repeat 2.1 with Always On Display off, always on, on tap and on a schedule. After each, open Nightstand. | "Last started" in the setup check (tap "Version") shows the time of the test, and the Always On Display line matches the phone's setting. | | | |
| 2.1c | Set Always On Display to always or tap to show, then start Nightstand by screen saver and by power button. | Taps do nothing and the power button only turns the screen off; the app says Nightstand stays off. | | | |
| 2.1b | Leave the dream running for ten minutes, then tap. | The clock shows, not the lock screen. | | | |
| 2.2 | Unplug the charger and wait for the screen timeout. | The dream does not start; the screen turns off normally. | | | |
| 2.3 | Start the dream with the adb start command while charging. | The dream starts immediately, background only. | | | |

### Clock

Defaults: 15 s timeout, inside the window, phone on its stand.

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 3.1 | **[hands-on]** With the dream showing the background, tap once. | The clock fades in (about 300 ms) showing the current time, and ticks each second. | | | |
| 3.2 | Wait without touching. | The clock fades out 15 s after the tap; the background stays. | | | |
| 3.3 | Tap, wait about 10 s, tap again while the clock is Visible; tap once more. | The second tap hides the clock at once; the third shows it for a full 15 s. | | | |
| 3.2a | **[hands-on]** View the clock in landscape with each font, with and without the date and alarm line. | The time nearly fills the screen and nothing is cut off. | | | |
| 3.2b | Set an alarm for tomorrow morning with "Show next alarm" on, then show the clock. Repeat with the alarm off, and with one more than 25 hours away. | An alarm clock icon and the alarm's time show under the clock only for the alarm within 25 hours, with a clear gap under the time in every font. | | | |
| 3.3a | Double tap, with the clock showing and again with it hidden. | The lock screen appears both times. | | | |
| 3.4 | Send 21 slow taps (`adb shell input tap 540 1170`, half a second apart). | The clock alternates between shown and hidden, then hides once after the timeout; logcat shows no duplicate tickers, errors or crashes. | | | |
| 3.5 | Start and stop the dream 3 times, then check `adb logcat -d *:W` for the app's PID. | No crash, no "ViewTreeLifecycleOwner not found", no app warnings or errors. | | | |
| 3.6 | **[hands-on]** Turn auto-rotate off, put the phone on its stand resting on a long edge, and tap. Repeat on the other long edge, then on both with auto-rotate on. | The clock reads upright along the long edge every time, not sideways or upside down. | | | |

### Exits

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 4.1 | With the dream running, press the power button (or `adb shell input keyevent KEYCODE_POWER`). | The dream ends and the screen turns off; pressing again shows the lock screen. | | | |
| 4.2 | **[hands-on]** With the dream running, unlock the phone (fingerprint, face or swipe). | The dream ends and the phone returns to normal use. | | | |

### Power button

Turn "Start with the power button" on, grant both permissions, and stay inside the hours.

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 4a.1 | **[hands-on]** Charging and on a long edge, press the power button. | The screen goes off and Nightstand opens within about 2 s and the clock shows by itself about a second later, then hides after the timeout. | | | |
| 4a.2 | Press the power button again. | The screen goes off and stays off. | | | |
| 4a.3 | **[hands-on]** Press the power button while holding the phone, then put it on its stand within a minute. | Nightstand opens once the phone has rested for about a second. | | | |
| 4a.4 | Press the power button while the screen saver is showing. | The screen goes off and stays off. | | | |
| 4a.5 | Unplug while Nightstand is showing. | It closes after about 3 s. With no charger the power button only turns the screen off, and `adb shell dumpsys activity services dev.lewisscoging.nightstand` lists no service. | | | |
| 4a.6 | Without opening the app, restart the phone, plug it in, wait a minute and repeat 4a.1. | It still works. | | | |
| 4a.7 | Leave Nightstand showing past the end time. | The screen times out and stays off. | | | |

### Gates

Taps must be ignored whenever a gate is closed, and a Visible clock must hide immediately when a gate closes. The dream never ends by itself.

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 5.1 | Turn "Nightstand mode" off in settings, start the dream, tap. | The background shows; taps are ignored. Turn it back on afterwards. | | | |
| 5.2 | Set a time window that excludes now, start the dream, tap. | Taps are ignored. Restore the window afterwards. | | | |
| 5.3 | Set a window that crosses midnight and includes now (for example start an hour ago, end before it). | Taps show the clock. | | | |
| 5.4 | Set the start and end times equal, start the dream, tap. | Taps show the clock at any time of day (always active). | | | |
| 5.5 | **[hands-on]** Phone reclined on a stand, resting on a long edge; tap. | The clock shows. | | | |
| 5.6 | **[hands-on]** Show the clock, then lay the phone flat on its back. | Within about 2 s the clock hides and taps are ignored. | | | |
| 5.7 | **[hands-on]** Show the clock, lay the phone face-down, wait 3 s, take an adb screenshot. | The screenshot shows no clock. | | | |
| 5.8 | **[hands-on]** Hold the phone in portrait, upright; tap. | Taps are ignored. | | | |
| 5.9 | **[hands-on]** Put the phone back on the stand; wait about 2 s; tap. | Taps work again. | | | |
| 5.10 | Turn "Require landscape" off; hold the phone in portrait (**[hands-on]**); tap. | The clock shows. Turn it back on afterwards. | | | |
| 5.11 | Exit the dream, then run `adb shell dumpsys sensorservice`. | No active sensor registration for `dev.lewisscoging.nightstand`. | | | |
| 5.12 | Set a time window that excludes now, start the dream and leave it running, then run `adb shell dumpsys sensorservice`. | No active sensor registration for `dev.lewisscoging.nightstand` while the dream runs outside the window. Restore the window afterwards. | | | |
| 5.13 | **[hands-on]** With "Require landscape" off, start the dream and hold the phone in portrait; switch "Require landscape" on while the dream runs, tap, then put the phone on its stand on a long edge and tap again after about a second. | Taps are ignored after the switch until the phone has rested on a long edge for about a second; then they show the clock. | | | |

### Settings

Change each setting in the app, start the dream over adb, tap, and confirm by screenshot or by looking.

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 6.1 | Screenshot the settings screen with `cmd uimode night no`. | Light mode looks right: readable text, no clipped rows. | | | |
| 6.2 | Screenshot the settings screen with `cmd uimode night yes`. | Dark mode looks right. | | | |
| 6.3 | Change the start and end times with the time picker. | The rows show the new times; the window behaves as in Gates. | | | |
| 6.4 | Set the clock timeout to 5 s, then to 120 s. | The clock hides after 5 s, then after 120 s. | | | |
| 6.5 | Set the clock format to 12h, then 24h, then System (try System with the phone set to both 12- and 24-hour). | 12h shows `h:mm` with no AM/PM; 24h shows `HH:mm`; System follows the phone's setting. | | | |
| 6.6 | Select each clock font: System, Digital, Bubble. | Each renders the time correctly and legibly; the date line stays in the system font. | | | |
| 6.7 | Select each text colour: White, Warm white, Red, Amber, Green, Cyan. | Each shows in the dream and is legible on true black. | | | |
| 6.8 | Select each background: True black, Dark grey, Midnight blue, Deep red. | Each shows in the dream; the clock stays legible on each. | | | |
| 6.9 | Set clock brightness to 5%, then 100%. | 5% is dim but readable; 100% is full colour. Non-black backgrounds dim with it. | | | |
| 6.10 | **[hands-on]** In a dark room, view the clock at 5% brightness. | Legible without being glaring. Record the result in Notes. | | | |
| 6.11 | Turn "Show date" on, then off. | A small date line appears under the clock, then disappears. | | | |
| 6.12 | Change several settings while the dream is running (for example colour and timeout). | The dream picks up the change live without restarting. | | | |
| 6.13 | Change every setting away from its default, force-stop the app (`adb shell am force-stop dev.lewisscoging.nightstand`) and relaunch it. | Every value persisted. | | | |
| 6.14 | Set the system font size to its largest. With each clock font and "Show date" on, view the clock in landscape, then with "Require landscape" off in portrait (**[hands-on]**). | The time and the date each stay on one line and inside the screen. Restore the font size afterwards. | | | |
| 6.15 | With "Show date" on, set the system language to Korean, then Arabic, then German; start the dream and tap after each change. | The date shows in each language and the dream does not crash. Restore the language afterwards. | | | |
| 6.16 | Set `cmd uimode night yes`, force-stop the app, then open it from the launcher. | No white flash before the settings screen draws. | | | |
| 6.17 | Change several switches away from their defaults, force-stop the app, then open it. | The controls appear with their stored values; none visibly flips from its default on open. | | | |

### Burn-in

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 7.1 | With "Burn-in protection" on and the timeout at 120 s, show the clock and screenshot just before and just after a minute boundary. | The clock is offset by a few pixels (at most 16 px) and the offset changes each minute. | | | |
| 7.2 | Turn "Burn-in protection" off and repeat. | The clock stays exactly centred. | | | |

### Timezone

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 8.1 | Turn automatic time zone off, change to a different zone, start the dream, tap. | The clock shows the new zone's time. Restore automatic time zone afterwards. | | | |
| 8.2 | Change the zone while the clock is Visible. | The clock switches to the new zone's time on the next second. | | | |

### Battery

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 9.1 | With the clock Hidden, read `adb shell dumpsys gfxinfo dev.lewisscoging.nightstand` twice, 2 minutes apart. | The total frame count does not increase. | | | |
| 9.2 | With the dream running, run `adb shell dumpsys power`. | No wake locks held by `dev.lewisscoging.nightstand`. | | | |
| 9.3 | Run `adb shell dumpsys batterystats --reset`, dream Hidden for 30 minutes, then `adb shell dumpsys batterystats dev.lewisscoging.nightstand`. | The app's CPU time is negligible. | | | |
| 9.4 | **[hands-on]** Overnight run: window covering the night, phone on its stand on charge, tapped during the night, taken off the stand in the morning. Then `adb shell dumpsys dropbox --print data_app_crash` and `--print data_app_anr`. | No crash or ANR from the package, no stuck clock, no battery anomaly under Settings > Battery. | | | |

### Offline

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 10.1 | Run `& "$env:ANDROID_HOME\build-tools\37.0.0\aapt2.exe" dump permissions <apk>` on the APK under test. | No `INTERNET` permission; the only permission is AndroidX's `dev.lewisscoging.nightstand.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. | | | |

### Upgrade

| # | Steps | Expected | Result | Date | Notes |
|---|---|---|---|---|---|
| 11.1 | Change several settings, then install the release APK over the installed release (`adb install -r app\build\outputs\apk\release\app-release.apk`). | The install succeeds without uninstalling, and every setting survives. | | | |
