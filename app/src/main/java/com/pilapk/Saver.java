package com.pilapk;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.WindowManager;

// Tasarruf aç/kapat mantığı; hem ekran hem arka plan servisi kullanır.
class Saver {
    static final String NUL = "\u0000null";
    final Context ctx;
    final SharedPreferences sp;
    String hdSize, hdDens;

    Saver(Context c) { ctx = c; sp = c.getSharedPreferences("pil", Context.MODE_PRIVATE); }

    boolean isOn() { return sp.getBoolean("on", false); }

    void turnOn() {
        sp.edit().putBoolean("on", true).apply();
        apply();
        buzz();
    }

    void turnOff() {
        sp.edit().putBoolean("on", false).apply();
        restore();
        buzz();
    }

    // tasarruf kendi titreşimini kapatsa da doğrudan motor çalışır
    void buzz() {
        Vibrator v = ctx.getSystemService(Vibrator.class);
        if (v != null) v.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE));
    }

    // Vekil APK'sına durdur/başlat (signature izni; Vekil yüklü değilse sessizce boşa gider)
    void vekil(String act) {
        ctx.sendBroadcast(new Intent("com.osman.vekil." + act).setPackage("com.osman.vekil"));
    }

    void apply() {
        vekil("PIL_DURDUR");
        hdSize = null; resolve("@SIZE"); // yazmadan önce hesapla
        for (int i = 0; i < MainActivity.ITEMS.length; i++) {
            String[] it = MainActivity.ITEMS[i];
            boolean ok = true;
            for (int j = 1; j + 2 < it.length; j += 3)
                ok &= put(it[j], it[j + 1], resolve(it[j + 2]));
            sp.edit().putBoolean("ok" + i, ok).apply();
        }
    }

    // HD+: gerçek ekranın 2/3'ü; yoğunluk da 2/3 olunca arayüz aynı boyutta kalır
    String resolve(String v) {
        if (!v.startsWith("@")) return v;
        android.graphics.Point p = new android.graphics.Point();
        ctx.getSystemService(WindowManager.class).getDefaultDisplay().getRealSize(p);
        if (hdSize == null) { hdSize = (p.x * 2 / 3) + "x" + (p.y * 2 / 3); hdDens = String.valueOf(ctx.getResources().getDisplayMetrics().densityDpi * 2 / 3); }
        return v.equals("@SIZE") ? hdSize : hdDens;
    }

    void restore() {
        vekil("PIL_BASLAT");
        for (String[] it : MainActivity.ITEMS)
            for (int j = 1; j + 2 < it.length; j += 3) {
                String k = "p|" + it[j] + "|" + it[j + 1];
                String prev = sp.getString(k, null);
                if (prev == null) continue;
                if (write(it[j], it[j + 1], prev.equals(NUL) ? null : prev)) sp.edit().remove(k).apply();
            }
    }

    int left() { int n = 0; for (String k : sp.getAll().keySet()) if (k.startsWith("p|")) n++; return n; }

    boolean put(String table, String key, String val) {
        String k = "p|" + table + "|" + key;
        if (!sp.contains(k)) { // eski değer yalnızca ilk uygulamada kaydedilir
            String old = read(table, key);
            sp.edit().putString(k, old == null ? NUL : old).apply();
        }
        return write(table, key, val);
    }

    String read(String table, String key) {
        ContentResolver cr = ctx.getContentResolver();
        switch (table) {
            case "system": return Settings.System.getString(cr, key);
            case "secure": return Settings.Secure.getString(cr, key);
            default: return Settings.Global.getString(cr, key);
        }
    }

    boolean write(String table, String key, String val) {
        ContentResolver cr = ctx.getContentResolver();
        try {
            switch (table) {
                case "system": Settings.System.putString(cr, key, val); break;
                case "secure": Settings.Secure.putString(cr, key, val); break;
                default: Settings.Global.putString(cr, key, val);
            }
            String now = read(table, key);
            return val == null ? now == null : val.equals(now); // yazılan değer gerçekten tuttu mu
        } catch (Exception e) { android.util.Log.w("pilapk", "write " + table + "/" + key, e); return false; }
    }
}
