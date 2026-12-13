package com.blackeagle1903.powertile;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

/** Does nothing except give us permission to call performGlobalAction(). */
public class PowerAccessibilityService extends AccessibilityService {
    static volatile PowerAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        instance = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Intentionally empty: PowerTile does not read screen content.
    }

    @Override
    public void onInterrupt() {
        // Intentionally empty.
    }
}
