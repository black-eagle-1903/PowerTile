package com.blackeagle1903.powertile;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Setup screen: enable the two permissions and test both actions. */
public class MainActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(24);
        root.addView(title);

        TextView help = new TextView(this);
        help.setText(R.string.setup_help);
        help.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(help);

        status = new TextView(this);
        status.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(status);

        addButton(root, R.string.btn_accessibility, v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        addButton(root, R.string.btn_admin, v -> {
            ComponentName admin = Actions.adminComponent(this);
            Intent i = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin);
            i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    getString(R.string.admin_explanation));
            startActivity(i);
        });

        addButton(root, R.string.btn_test_power, v -> Actions.showPowerMenu(this));
        addButton(root, R.string.btn_test_sleep, v -> Actions.sleepNow(this));

        addButton(root, R.string.btn_remove_admin, v -> {
            DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
            if (dpm != null) {
                dpm.removeActiveAdmin(Actions.adminComponent(this));
            }
            refreshStatus();
        });

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        String a = getString(Actions.isAccessibilityReady() ? R.string.on : R.string.off);
        String d = getString(Actions.isAdminActive(this) ? R.string.on : R.string.off);
        status.setText(getString(R.string.status_fmt, a, d));
    }

    private void addButton(LinearLayout parent, int textRes, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(textRes);
        b.setOnClickListener(l);
        parent.addView(b);
    }
}
