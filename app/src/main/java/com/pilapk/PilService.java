package com.pilapk;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

// Yaklaşık 15 dakikada bir uyanıp pile bakar ve kapanır; LIMIT'e düşünce tasarrufu açar, şarj takılınca kapatır.
public class PilService extends JobService {
    static final int LIMIT = 7; // kontrol seyrek olduğu için pay bırakıldı

    static void kur(Context c) {
        JobScheduler js = c.getSystemService(JobScheduler.class);
        if (js.getPendingJob(1) != null) return; // yeniden kurmak süreyi sıfırlar
        js.schedule(new JobInfo.Builder(1, new ComponentName(c, PilService.class))
            .setPeriodic(15 * 60 * 1000L).build());
    }

    @Override public boolean onStartJob(JobParameters p) {
        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (b == null) return false;
        boolean chg = b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
        int pct = b.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) * 100 / b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        Saver s = new Saver(this);
        if (!chg) s.sp.edit().putBoolean("sarjda", false).apply();
        // şarj takılınca kapat (şarjdayken elle açıldıysa dokunma); kendisi açtıysa LIMIT'in üstünde de kapat
        if (s.isOn() && ((chg && !s.sp.getBoolean("sarjda", false)) || (pct > LIMIT && s.sp.getBoolean("oto", false))))
            s.turnOff();
        // elle kapatılırsa tekrar tetiklenmesin diye yalnızca LIMIT'in üstüne çıkınca silah kurulur
        if (pct > LIMIT || chg) s.sp.edit().putBoolean("armed", true).apply();
        else if (s.sp.getBoolean("armed", true) && !s.isOn() && android.provider.Settings.System.canWrite(this)) {
            s.sp.edit().putBoolean("armed", false).putBoolean("oto", true).apply();
            s.turnOn();
        }
        return false;
    }

    @Override public boolean onStopJob(JobParameters p) { return false; }
}
