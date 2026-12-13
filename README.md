# PowerTile

Tiny Android app that adds a **Power menu** tile and a **Sleep** tile to the
Quick Settings panel (the top swipe-down menu), plus an optional home screen
widget. Made for old devices (for example the Huawei MediaPad T5) that have no
power button in the notification shade.

No root required. No internet permission. No dependencies.

## How it works

| Feature | Mechanism |
| --- | --- |
| Power menu (shutdown / restart) | `AccessibilityService.performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)` opens the same system dialog as a long press on the physical power button. |
| Sleep (screen off) | `DevicePolicyManager.lockNow()` through a device admin with only the `force-lock` policy. |

The accessibility service does not read the screen (`canRetrieveWindowContent="false"`).

## Build

Push this repository to GitHub. The **Build APK** workflow runs on every push
(or start it manually from the *Actions* tab). Download the `PowerTile-debug-apk`
artifact, unzip it and install `app-debug.apk` on the device.

Local build (JDK 17, Android SDK, Gradle 8.5):

```
gradle assembleDebug
```

## Setup on the device

1. Open **PowerTile**.
2. Tap *Open accessibility settings*, find **PowerTile** and turn it on.
3. Tap *Enable device admin* and confirm.
4. Pull down the notification shade, tap the edit (pencil) icon and drag
   **Power menu** and **Sleep** into the active tiles.
5. Optional: long press the home screen, open *Widgets* and add **PowerTile**.

## Notes

- Before uninstalling, open the app and tap *Remove device admin*
  (or disable it in Settings > Security > Device administrators).
- Some EMUI versions hide third-party tiles until they are added in the edit mode.
  The widget is the fallback.
- Android 8 has no accessibility action for locking the screen (added in
  Android 9), which is why Sleep uses device admin.
- After `lockNow()` the device may ask for biometrics/PIN if a lock method is set.

## License

MIT
