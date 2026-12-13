package com.blackeagle1903.powertile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Fired by an alarm shortly after Sleep (Android 8 fallback) to restore the screen timeout. */
public class RestoreReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Actions.restoreTimeout(context);
    }
}
