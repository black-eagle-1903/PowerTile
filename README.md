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
| Sleep, Android 9+ | `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`: a normal system lock, so face unlock keeps working. |
| Sleep, Android 8 | No accessibility lock action exists. The screen timeout is shortened for a moment (Android enforces roughly 10 s minimum), so the screen turns off like a normal timeout, then the original timeout is restored by an alarm. Needs the "modify system settings" permission. |

PowerTile used `DevicePolicyManager.lockNow()` in v1.0. That forces strong authentication
(PIN/pattern) after every Sleep and disables face unlock, so device admin was removed in v1.1.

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
3. Android 8 or older only: tap *Allow modifying system settings* and enable it.
4. Pull down the notification shade, tap the edit (pencil) icon and drag
   **Power menu** and **Sleep** into the active tiles.
5. Optional: long press the home screen, open *Widgets* and add **PowerTile**.

## Notes

- Some EMUI versions hide third-party tiles until they are added in the edit mode.
  The widget is the fallback.
- On Android 8 the screen goes dark about 10 seconds after tapping Sleep, and the
  lock delay follows your normal "automatically lock" setting.

## License

MIT
