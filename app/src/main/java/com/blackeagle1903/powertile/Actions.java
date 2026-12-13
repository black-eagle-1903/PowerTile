package com.blackeagle1903.powertile;

import android.accessibilityservice.AccessibilityService;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.widget.Toast;

/** Shared logic for tiles, widget and the main screen. */
final class Actions {
    private static final String PREFS = "powertile";
    private static final String KEY_ORIGINAL_TIMEOUT = "original_timeout";
    private static final int FAST_TIMEOUT_MS = 1000;
    private static final long RESTORE_DELAY_MS = 15000;

    private Actions() {}

    static boolean isAccessibilityReady() {
        return PowerAccessibilityService.instance != null;
    }

    /** Android 8 and older have no accessibility "lock screen" action, so Sleep needs this. */
    static boolean needsWriteSettings() {
        return Build.VERSION.SDK_INT < 28;
    }

    static boolean canWriteSettings(Context c) {
        return Settings.System.canWrite(c);
    }

    /** Intent that opens the PowerTile setup screen. */
    static Intent setupIntent(Context c) {
        Intent i = new Intent(c, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return i;
    }

    /** Opens the system power menu. Returns false if the accessibility service is not enabled. */
    static boolean showPowerMenu(Context c) {
        return runGlobalAction(c, AccessibilityService.GLOBAL_ACTION_POWER_DIALOG);
    }

    /**
     * Turns the screen off like a short press on the power button.
     * Returns false if a required permission is missing.
     */
    static boolean sleepNow(Context c) {
        if (Build.VERSION.SDK_INT >= 28) {
            // Normal system lock: biometrics (face unlock) keep working.
            return runGlobalAction(c, AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN);
        }
        return sleepByTimeout(c);
    }

    private static boolean runGlobalAction(Context c, int action) {
        if (!isAccessibilityReady()) {
            Toast.makeText(c, R.string.need_accessibility, Toast.LENGTH_LONG).show();
            return false;
        }
        closeShade(c);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            PowerAccessibilityService s = PowerAccessibilityService.instance;
            if (s != null) {
                s.performGlobalAction(action);
            }
        }, 300);
        return true;
    }

    private static void closeShade(Context c) {
        try {
            c.sendBroadcast(new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));
        } catch (Exception ignored) {
            // Restricted on newer Android versions; harmless to skip.
        }
    }

    /**
     * Android 8 fallback: shorten the screen timeout so the screen turns off by itself
     * (a normal timeout, not a device-admin lock), then restore the original value.
     * Android enforces a minimum of about 10 seconds.
     */
    private static boolean sleepByTimeout(Context c) {
        if (!canWriteSettings(c)) {
            Toast.makeText(c, R.string.need_write_settings, Toast.LENGTH_LONG).show();
            return false;
        }
        Context app = c.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        ContentResolver cr = app.getContentResolver();

        // If a previous sleep is still pending, put the real value back first.
        restoreTimeout(app);

        int original = Settings.System.getInt(cr, Settings.System.SCREEN_OFF_TIMEOUT, 60000);
        prefs.edit().putInt(KEY_ORIGINAL_TIMEOUT, original).apply();
        Settings.System.putInt(cr, Settings.System.SCREEN_OFF_TIMEOUT, FAST_TIMEOUT_MS);

        // The alarm survives if our process is killed, so the timeout is always restored.
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = PendingIntent.getBroadcast(app, 3,
                new Intent(app, RestoreReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (am != null) {
            am.set(AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + RESTORE_DELAY_MS, pi);
        }
        closeShade(app);
        return true;
    }

    /** Puts the original screen timeout back if a sleep request changed it. */
    static void restoreTimeout(Context c) {
        Context app = c.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int original = prefs.getInt(KEY_ORIGINAL_TIMEOUT, -1);
        if (original < 0) {
            return;
        }
        if (canWriteSettings(app)) {
            Settings.System.putInt(app.getContentResolver(),
                    Settings.System.SCREEN_OFF_TIMEOUT, original);
        }
        prefs.edit().remove(KEY_ORIGINAL_TIMEOUT).apply();
    }
}
