package com.pilapk;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    static final int RED = 0xFFC0141F, RED_L = 0xFFE8323E, CARD = 0xFF1A0A0C;
    static final String NUL = "\u0000null";

    // {başlık, tablo, anahtar, değer, tablo, anahtar, değer, ...}
    static final String[][] ITEMS = {
        {"Hareket yumuşaklığı: Standart (60 Hz)", "secure", "refresh_rate_mode", "0"},
        {"Karanlık mod", "secure", "ui_night_mode", "2"},
        {"Uyarlanabilir parlaklık kapalı, parlaklık kısık", "system", "screen_brightness_mode", "0", "system", "screen_brightness", "20"},
        {"Ekran zaman aşımı: 15 sn", "system", "screen_off_timeout", "15000"},
        {"Always On Display kapalı", "system", "aod_mode", "0"},
        {"Titreşim ve dokunma geri bildirimi kapalı", "system", "haptic_feedback_enabled", "0"},
        {"Konum kapalı", "secure", "location_mode", "0"},
        {"Wi-Fi ve Bluetooth taraması kapalı", "global", "wifi_scan_always_enabled", "0", "global", "ble_scan_always_enabled", "0"},
        {"Animasyonlar kapalı", "global", "window_animation_scale", "0", "global", "transition_animation_scale", "0", "global", "animator_duration_scale", "0"},
        {"Dokunma, tuş ve şarj sesleri kapalı", "system", "sound_effects_enabled", "0", "system", "dtmf_tone", "0", "secure", "charging_sounds_enabled", "0"},
        {"Çözünürlük HD+ (720p)", "global", "display_size_forced", "@SIZE", "global", "display_density_forced", "@DENS"},
        {"Güç tasarrufu modu", "global", "low_power", "1"},
    };

    // satıra dokununca açılacak ayar sayfası (ITEMS ile aynı sıra)
    static final String[] TARGET = {
        "Settings$HighRefreshRatesSettingsActivity", "Settings$DarkModeSettingsActivity", "Settings$AdaptiveBrightnessActivity",
        "Settings$LockscreenSettingsActivity", "Settings$SecVibrationIntensitySettingsActivity",
        "Settings$LocationSettingsActivity", "Settings$ScanningSettingsActivity", "Settings$DevelopmentSettingsActivity",
        "Settings$SecSoundSystemSoundSettingsActivity", "Settings$DisplaySettingsActivity", "Settings$BatterySaverSettingsActivity",
    };
    // elle yapılacaklar: {başlık, hedef}
    static final String[][] MANUAL = {
        {"Uçak modunu aç", "android.settings.AIRPLANE_MODE_SETTINGS"},
        {"Wi-Fi'yi kapat", "android.settings.WIFI_SETTINGS"},
        {"Bluetooth'u kapat", "android.settings.BLUETOOTH_SETTINGS"},
        {"5G'yi kapat (LTE/3G/2G)", "Settings$MobileNetworkActivity"},
        {"Veri tasarrufunu aç", "Settings$DataSaverSummaryActivity"},
    };

    Saver saver;
    SharedPreferences sp;
    boolean on, batteryLow;
    View thumb, track;
    TextView status, batt;
    TextView[] marks = new TextView[ITEMS.length];

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        saver = new Saver(this);
        sp = saver.sp;
        on = sp.getBoolean("on", false);
        startForegroundService(new Intent(this, PilService.class));
        if (android.os.Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        sp.edit().remove("p|system|lockscreen_sounds_enabled").remove("bs").apply(); // eski sürümden kalan, geri okunamayan kayıt

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(20), dp(40), dp(20), dp(20));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF050505, 0xFF2A0509});
        root.setBackground(bg);

        ImageView ic = new ImageView(this);
        ic.setImageResource(R.drawable.ic_battery);
        root.addView(ic, new LinearLayout.LayoutParams(dp(72), dp(72)));

        batt = text("", 16, 0xFFDDDDDD, true);
        batt.setPadding(0, dp(6), 0, 0);
        root.addView(batt);

        // toggle
        FrameLayout tg = new FrameLayout(this);
        track = new View(this);
        thumb = new View(this);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(dp(180), dp(88));
        tg.addView(track, tp);
        FrameLayout.LayoutParams th = new FrameLayout.LayoutParams(dp(72), dp(72));
        th.topMargin = dp(8); th.leftMargin = dp(8);
        tg.addView(thumb, th);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(dp(180), dp(88));
        tl.topMargin = dp(36);
        root.addView(tg, tl);
        tg.setOnClickListener(v -> toggle());

        status = text("", 14, 0xFFBBBBBB, true);
        status.setPadding(0, dp(14), 0, dp(14));
        root.addView(status);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        View pil = row("Pil", null, "com.samsung.android.sm.ACTION_BATTERY");
        ((TextView) ((LinearLayout) pil).getChildAt(0)).setTypeface(Typeface.DEFAULT_BOLD);
        list.addView(pil);
        for (String[] m : MANUAL) list.addView(row(m[0], null, m[1]));
        for (int i = 0; i < ITEMS.length; i++) {
            View r = row(ITEMS[i][0], null, TARGET[i]);
            marks[i] = (TextView) ((LinearLayout) r).getChildAt(1);
            list.addView(r);
        }        ScrollView sv = new ScrollView(this);
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
        if (!on && left() > 0) saver.restore(); // yarım kalmış geri almayı tamamla
        render(false);
    }

    final BroadcastReceiver rx = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            int st = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean chg = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL;
            int pct = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100 / i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            batteryLow = pct <= PilService.LIMIT && !chg;
            batt.setText("%" + pct
                + "  ·  " + (chg ? "şarj oluyor" : "şarjda değil"));
        }
    };

    @Override protected void onResume() { // servis otomatik açmış olabilir
        super.onResume();
        on = sp.getBoolean("on", false); render(false);
        registerReceiver(rx, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)); }
    @Override protected void onPause() { super.onPause(); unregisterReceiver(rx); }
    View row(String label, String unused, String target) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable c = new GradientDrawable();
        c.setColor(CARD); c.setCornerRadius(dp(20));
        row.setBackground(c);
        TextView t = text("•  " + label, 14, Color.WHITE, false);
        t.setGravity(Gravity.START);
        row.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(text("", 16, RED_L, true));
        android.widget.ImageView arrow = new android.widget.ImageView(this);
        arrow.setImageResource(R.drawable.ic_arrow);
        row.addView(arrow, new LinearLayout.LayoutParams(dp(24), dp(24)));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.bottomMargin = dp(6);
        row.setLayoutParams(rp);
        row.setOnClickListener(v -> open(target));
        return row;
    }

    void open(String t) {
        try {
            Intent i = t.startsWith("Settings$")
                ? new Intent().setClassName("com.android.settings", "com.android.settings." + t) : new Intent(t);
            startActivity(i);
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }
    TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    void toggle() {
        if (!on && !Settings.System.canWrite(this)) {
            // WRITE_SETTINGS adb ile verilmediyse kullanıcıdan iste
            startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, android.net.Uri.parse("package:" + getPackageName())));
            return;
        }
        on = !on;
        if (on) saver.turnOn(); else saver.turnOff();
        sp.edit().putBoolean("armed", on || !batteryLow).apply();
        render(true);
    }

    void render(boolean animate) {
        GradientDrawable t = new GradientDrawable();
        t.setCornerRadius(dp(44));
        t.setColor(on ? RED : 0xFF2B2B2B);
        track.setBackground(t);
        GradientDrawable h = new GradientDrawable();
        h.setShape(GradientDrawable.OVAL);
        h.setColor(on ? Color.WHITE : 0xFF777777);
        thumb.setBackground(h);
        float x = on ? dp(180 - 72 - 16) : 0;
        if (animate) thumb.animate().translationX(x).setDuration(180).start(); else thumb.setTranslationX(x);
        boolean miss = !on && left() > 0;
        status.setText(miss ? "GERİ ALMA EKSİK (" + left() + ")" : "");
        status.setTextColor(RED_L);
        status.setVisibility(miss ? View.VISIBLE : View.GONE);
        for (int i = 0; i < ITEMS.length; i++) {
            if (!on) marks[i].setText("");
            else marks[i].setText(sp.getBoolean("ok" + i, false) ? "✓" : "✕");
        }
    }

    int left() { return saver.left(); }
}
