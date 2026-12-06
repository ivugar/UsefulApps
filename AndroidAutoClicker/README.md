# AutoClicker for Android

A simple autoclicker: a red target on the screen and a floating panel
(▶/■ — start/stop, ✥ — drag the panel, ⚙ — settings, ✕ — hide).
Taps at the center of the target at the interval you set; the number of clicks can be limited.

Author: ivugar — https://github.com/ivugar, ivugar@gmail.com

**Download APK:** https://github.com/ivugar/UsefulApps/releases/download/autoclicker-latest/autoclicker.apk

Tested: installs and works on a Xiaomi phone (HyperOS).

## Installation

1. Download `autoclicker.apk` to the phone and install it (allow installs from unknown sources).
2. Open "AutoClicker" → "Enable in Accessibility settings" → turn on "AutoClicker".
3. If the switch is greyed out on Android 13+: Settings → Apps → AutoClicker → ⋮ →
   "Allow restricted settings", then repeat step 2.

If Google Play Protect blocks the install ("App blocked to protect your device"), turn off
Play Store → profile → Play Protect → ⚙ → "Scan apps with Play Protect", install, then turn it back on.

## How it works

- `app/src/main/java/com/ibrahimli/autoclicker/ClickService.java` — the accessibility service:
  draws the target and the panel (`TYPE_ACCESSIBILITY_OVERLAY`, no separate overlay permission needed)
  and taps via `dispatchGesture`. While clicking, the target becomes "transparent" to touches.
- `app/src/main/java/com/ibrahimli/autoclicker/MainActivity.java` — the settings screen
  (interval in ms, minimum 20; number of clicks, 0 — unlimited), stored in `SharedPreferences`.
  It has its own header and takes its padding from `WindowInsets`: on Android 15 the window draws under the system bars.
- Java, no AndroidX, minSdk 24, targetSdk 35, AGP 8.7.3, Gradle 8.14.3 (no wrapper —
  the workflow installs Gradle).

## Build

The APK is built in GitHub Actions (`.github/workflows/android-autoclicker.yml`) on every push
touching `AndroidAutoClicker/` and published to the `autoclicker-latest` Release
(the file is overwritten). It can also be run by hand: Actions → Build AutoClicker APK → Run workflow.

A **release** build is produced: the debug APK did not install on Xiaomi ("App not installed").
The permanent signing key is stored encrypted in `signing/autoclicker.jks.enc` (AES-256, PBKDF2);
the `SIGNING_PASSWORD` repository secret decrypts it, so each new version installs over the previous one.
Without that secret the workflow signs with a throwaway key, and such a build cannot update an installed app.

Bump `versionCode`/`versionName` in `app/build.gradle` on changes.
