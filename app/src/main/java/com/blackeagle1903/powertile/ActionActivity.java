package com.blackeagle1903.powertile;

import android.app.Activity;
import android.os.Bundle;

/** Invisible activity: runs one action (from the widget) and closes immediately. */
public class ActionActivity extends Activity {
    static final String ACTION_POWER = "com.blackeagle1903.powertile.POWER";
    static final String ACTION_SLEEP = "com.blackeagle1903.powertile.SLEEP";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String action = getIntent() != null ? getIntent().getAction() : null;
        boolean ok = true;
        if (ACTION_POWER.equals(action)) {
            ok = Actions.showPowerMenu(this);
        } else if (ACTION_SLEEP.equals(action)) {
            ok = Actions.sleepNow(this);
        }
        if (!ok) {
            startActivity(Actions.setupIntent(this));
        }
        finish();
    }
}
