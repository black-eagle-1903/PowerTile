# PowerTile

Tiny Android app that adds a **Power menu** tile and a **Sleep** tile to the
Quick Settings panel (the top swipe-down menu). Made for old devices (for example
the Huawei MediaPad T5) that have no power button in the notification shade.

No root required. No internet permission. No dependencies.

## How it works

| Feature | Mechanism |
| --- | --- |
| Power menu (shutdown / restart) | `AccessibilityService.performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)` opens the same system dialog as a long press on the physical power button. |
| Sleep, Android 9+ | `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`: a normal system lock, so face unlock keeps working. |
| Sleep, Android 8 | No accessibility lock action exists. The screen timeout is shortened for a moment (Android enforces roughly 10 s minimum), so the screen turns off like a normal timeout, then the original timeout is restored by an alarm (or after a reboot). Needs the "modify system settings" permission. |

The accessibility service does not read the screen (`canRetrieveWindowContent="false"`).

## Install

Download the latest `PowerTile-x.y.z.apk` from the **Releases** page and install it.

## Setup on the device

1. Open **PowerTile**.
2. Tap *Open accessibility settings*, find **PowerTile** and turn it on.
3. Android 8 or older only: tap *Allow modifying system settings* and enable it.
4. Pull down the notification shade, tap the edit (pencil) icon and drag
   **Power menu** and **Sleep** into the active tiles.

## Notes

- Some EMUI versions need a short wait or a reboot before new tiles appear in the edit list.
- On Android 8 the screen goes dark about 10 seconds after tapping Sleep, and the
  lock delay follows your normal "automatically lock" setting.

## Release (maintainers)

Builds run in GitHub Actions (`.github/workflows/release.yml`). Every push produces a
`PowerTile-release-apk` workflow artifact.

To publish a version, create a GitHub release with a new tag such as `v1.0.0`
(or push the tag: `git tag v1.0.0 && git push origin v1.0.0`). The workflow builds
`PowerTile-1.0.0.apk` and attaches it to that release.

Signing: the release APK is signed with the standard Android debug key, so there is no
keystore and there are no secrets to manage. The key is generated fresh on every CI run,
so a new APK cannot be installed over an older one: uninstall the old version first.
A real signing key is only needed if the app is published on Google Play.

## License

MIT
