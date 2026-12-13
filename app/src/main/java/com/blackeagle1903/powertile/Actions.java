package com.blackeagle1903.powertile;

import android.accessibilityservice.AccessibilityService;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/** Shared logic for tiles, widget and the main screen. */
final class Actions {
    private Actions() {}

    static ComponentName adminComponent(Context c) {
        return new ComponentName(c, SleepAdminReceiver.class);
    }

    static boolean isAccessibilityReady() {
        return PowerAccessibilityService.instance != null;
    }

    static boolean isAdminActive(Context c) {
        DevicePolicyManager dpm = (DevicePolicyManager) c.getSystemService(Context.DEVICE_POLICY_SERVICE);
        return dpm != null && dpm.isAdminActive(adminComponent(c));
    }

    /** Intent that opens the PowerTile setup screen. */
    static Intent setupIntent(Context c) {
        Intent i = new Intent(c, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return i;
    }

    /** Opens the system power menu. Returns false if the accessibility service is not enabled. */
    static boolean showPowerMenu(Context c) {
        if (!isAccessibilityReady()) {
            Toast.makeText(c, R.string.need_accessibility, Toast.LENGTH_LONG).show();
            return false;
        }
        try {
            // Close the notification shade first so the dialog is not hidden behind it.
            c.sendBroadcast(new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));
        } catch (Exception ignored) {
            // Restricted on newer Android versions; harmless to skip.
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            PowerAccessibilityService s = PowerAccessibilityService.instance;
            if (s != null) {
                s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_POWER_DIALOG);
            }
        }, 300);
        return true;
    }

    /** Turns the screen off and locks the device. Returns false if device admin is not enabled. */
    static boolean sleepNow(Context c) {
        if (!isAdminActive(c)) {
            Toast.makeText(c, R.string.need_admin, Toast.LENGTH_LONG).show();
            return false;
        }
        DevicePolicyManager dpm = (DevicePolicyManager) c.getSystemService(Context.DEVICE_POLICY_SERVICE);
        dpm.lockNow();
        return true;
    }
}
