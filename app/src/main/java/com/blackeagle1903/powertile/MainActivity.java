package com.blackeagle1903.powertile;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Setup screen: enable the permissions and test both actions. */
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
        String helpText = getString(R.string.setup_help);
        if (Actions.needsWriteSettings()) {
            helpText += "\n\n" + getString(R.string.setup_help_old);
        }
        help.setText(helpText);
        help.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(help);

        status = new TextView(this);
        status.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(status);

        addButton(root, R.string.btn_accessibility, v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        if (Actions.needsWriteSettings()) {
            addButton(root, R.string.btn_write_settings, v -> {
                Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
            });
        }

        addButton(root, R.string.btn_test_power, v -> Actions.showPowerMenu(this));
        addButton(root, R.string.btn_test_sleep, v -> Actions.sleepNow(this));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Actions.restoreTimeout(this);
        refreshStatus();
    }

    private String onOff(boolean on) {
        return getString(on ? R.string.on : R.string.off);
    }

    private void refreshStatus() {
        String s = getString(R.string.status_a, onOff(Actions.isAccessibilityReady()));
        if (Actions.needsWriteSettings()) {
            s += "\n" + getString(R.string.status_w, onOff(Actions.canWriteSettings(this)));
        }
        status.setText(s);
    }

    private void addButton(LinearLayout parent, int textRes, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(textRes);
        b.setOnClickListener(l);
        parent.addView(b);
    }
}
