package local.anbolt.mobiledata;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.app.StatusBarManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class Setup extends Activity {
    private static final int TEAL = 0xff006454;
    private LinearLayout body;
    private Button permission;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(TEAL);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xfff5f8f6);
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(24), dp(12), dp(24), dp(28));
        scroll.addView(body);
        text("Mobile data switch", 28);
        text("Tap the arrows in Quick Settings to turn mobile data on or off. A highlighted button means data is on.", 16);
        Switch enabled = new Switch(this);
        enabled.setText("Enable button");
        enabled.setTextSize(18);
        enabled.setTextColor(TEAL);
        enabled.setPadding(0, dp(18), 0, dp(8));
        enabled.setChecked(getPreferences(MODE_PRIVATE).getBoolean("enabled", true));
        enabled.setOnCheckedChangeListener((v, checked) ->
                getPreferences(MODE_PRIVATE).edit().putBoolean("enabled", checked).apply());
        body.addView(enabled);
        text("1  Allow silent signals", 19);
        text("The button posts a short, silent notification for Samsung Modes and Routines. This app cannot read your notifications.", 15);
        permission = button("Allow notifications", v -> {
            if (Build.VERSION.SDK_INT >= 33 && !notifications() && !getPreferences(MODE_PRIVATE).getBoolean("asked", false)) {
                getPreferences(MODE_PRIVATE).edit().putBoolean("asked", true).apply();
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            } else {
                startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
            }
        });
        text("2  Set up two Samsung routines", 19);
        text("In Routines, tap + and choose If → Notification received. Allow notification access for Modes and Routines if prompted. This lets Samsung read other notifications too.", 15);
        text("Select only Mobile data switch and choose the keyword option. Under Then, choose Connections → Mobile data. Save each routine separately.", 15);
        text("DataOn  →  On\nDataOff  →  Off", 17);
        button("Open Routines", v -> {
            try {
                startActivity(new Intent("com.samsung.android.app.routines.action.LAUNCH_ROUTINE_TAB")
                        .setPackage("com.samsung.android.app.routines"));
            } catch (ActivityNotFoundException | SecurityException e) {
                toast("Open Settings → Modes and Routines → Routines");
            }
        });
        text("3  Add the button", 19);
        text("Use the Quick Settings pencil to move the new button or remove the original Samsung button.", 15);
        if (Build.VERSION.SDK_INT >= 33) button("Add to Quick Settings", v ->
                getSystemService(StatusBarManager.class).requestAddTileService(
                        new ComponentName(this, DataTile.class), "Mobile data",
                        Icon.createWithResource(this, R.drawable.data), getMainExecutor(),
                        result -> toast(result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                                result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                                ? "Button is in Quick Settings" : "Use the pencil in Quick Settings to add the button")));
        text("To remove", 19);
        text("Delete both routines, then uninstall Mobile data switch. If you enabled notification access for Samsung only for these routines, you can turn it off again.", 15);
        button("App settings", v -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()))));
        setContentView(scroll);
    }

    private boolean notifications() { return getSystemService(NotificationManager.class).areNotificationsEnabled(); }
    @Override protected void onResume() {
        super.onResume();
        permission.setText(notifications() ? "Notifications allowed · Settings" : "Allow notifications");
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }
    private void text(String content, int size) {
        TextView view = new TextView(this);
        view.setText(content);
        view.setTextSize(size);
        boolean heading = size > 16;
        view.setTypeface(Typeface.DEFAULT, heading ? Typeface.BOLD : Typeface.NORMAL);
        view.setTextColor(heading ? TEAL : 0xff293a37);
        view.setLineSpacing(dp(2), 1f);
        view.setPadding(0, dp(heading ? 16 : 7), 0, dp(4));
        body.addView(view);
    }
    private Button button(String label, View.OnClickListener action) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextSize(15);
        button.setTextColor(0xffffffff);
        button.setBackgroundTintList(ColorStateList.valueOf(TEAL));
        button.setOnClickListener(action);
        body.addView(button);
        return button;
    }
}
