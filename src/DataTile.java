package local.anbolt.mobiledata;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.telephony.TelephonyManager;

public final class DataTile extends TileService {
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean listening, busy;
    private final ContentObserver observer = new ContentObserver(main) {
        @Override public void onChange(boolean selfChange) { render(); }
    };

    private boolean allowed() {
        return getSharedPreferences("Setup", MODE_PRIVATE).getBoolean("enabled", true);
    }

    private boolean enabled() {
        return getSystemService(TelephonyManager.class).isDataEnabled();
    }

    private void render() {
        if (!listening) return;
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean on = enabled();
        tile.setLabel("Mobile data");
        tile.setState(!allowed() ? Tile.STATE_UNAVAILABLE : on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setStateDescription(on ? "On" : "Off");
        tile.updateTile();
    }

    @Override public void onStartListening() {
        if (!listening) {
            getContentResolver().registerContentObserver(Settings.Global.getUriFor("mobile_data"), false, observer);
            listening = true;
        }
        render();
    }

    @Override public void onStopListening() {
        if (listening) getContentResolver().unregisterContentObserver(observer);
        listening = false;
    }

    @Override public void onClick() {
        if (isLocked()) unlockAndRun(this::toggle);
        else toggle();
    }

    private void toggle() {
        if (busy || !allowed()) return;
        busy = true;
        boolean target = !enabled();
        NotificationManager manager = getSystemService(NotificationManager.class);
        NotificationChannel signals = new NotificationChannel("signals", "Routine signals", NotificationManager.IMPORTANCE_MIN);
        signals.setShowBadge(false);
        signals.enableVibration(false);
        signals.setSound(null, null);
        manager.createNotificationChannel(signals);
        if (!manager.areNotificationsEnabled() || manager.getNotificationChannel("signals").getImportance() == 0) {
            busy = false;
            getQsTile().setLabel("Allow notifications");
            getQsTile().updateTile();
            return;
        }
        Notification signal = new Notification.Builder(this, "signals")
                .setContentTitle("Mobile data switch")
                .setContentText(target ? "DataOn" : "DataOff")
                .setSmallIcon(R.drawable.data)
                .setOnlyAlertOnce(true)
                .setTimeoutAfter(2500)
                .setLocalOnly(true)
                .build();
        manager.notify(1, signal);
        long deadline = SystemClock.elapsedRealtime() + 3000;
        main.postDelayed(new Runnable() {
            @Override public void run() {
                if (enabled() == target) {
                    manager.cancel(1);
                    busy = false;
                    render();
                } else if (SystemClock.elapsedRealtime() < deadline) {
                    main.postDelayed(this, 100);
                } else {
                    busy = false;
                    if (listening && getQsTile() != null) {
                        getQsTile().setLabel("Check routines");
                        getQsTile().updateTile();
                    }
                }
            }
        }, 100);
    }
}
