package com.pilapk;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.IBinder;

// Arka planda pili izler; %5'e düşünce (şarjda değilse) tasarrufu açar.
public class PilService extends Service {
    static final int LIMIT = 5;
    BroadcastReceiver rx;

    @Override public int onStartCommand(Intent i, int f, int id) {
        if (rx != null) return START_STICKY;
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("pil", "Pil izleme", NotificationManager.IMPORTANCE_MIN));
        startForeground(1, new Notification.Builder(this, "pil")
            .setSmallIcon(R.drawable.ic_battery).setContentTitle("Pil Tasarruf Yap: %" + LIMIT + "'te tasarrufu açar").build());
        rx = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent b) {
                int st = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                boolean chg = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL;
                int pct = b.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) * 100 / b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                Saver s = new Saver(c);
                // elle kapatılırsa tekrar tetiklenmesin diye yalnızca %5'in üstüne çıkınca silah kurulur
                if (pct > LIMIT || chg) s.sp.edit().putBoolean("armed", true).apply();
                else if (s.sp.getBoolean("armed", true) && !s.isOn() && android.provider.Settings.System.canWrite(c)) {
                    s.sp.edit().putBoolean("armed", false).apply();
                    s.turnOn();
                }
            }
        };
        registerReceiver(rx, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        return START_STICKY;
    }

    @Override public void onDestroy() { if (rx != null) unregisterReceiver(rx); }
    @Override public IBinder onBind(Intent i) { return null; }
}
