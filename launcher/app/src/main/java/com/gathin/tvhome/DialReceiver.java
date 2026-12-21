package com.gathin.tvhome;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/** Explicit, DUMP-protected command from the paired ADB shell. */
public final class DialReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!"com.gathin.tvhome.APPLY".equals(intent.getAction())) return;
        String name = intent.getStringExtra("theme");
        for (DialTheme theme : DialTheme.values()) {
            if (!theme.name().equals(name)) continue;
            Config.load(context); // Resolve any newly pushed theme before saving the selection.
            SharedPreferences prefs = context.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE);
            boolean light = intent.getBooleanExtra("light", false);
            boolean saved = prefs.edit().putString("dial_theme", name)
                    .putBoolean("dial_light", light)
                    .putLong(Config.SETTINGS_REVISION_KEY, prefs.getLong(Config.SETTINGS_REVISION_KEY, 0) + 1)
                    .commit();
            if (saved) setResult(1, "dial-" + name + "-" + light, null);
            return;
        }
    }
}
