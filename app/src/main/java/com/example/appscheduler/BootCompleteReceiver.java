package com.example.appscheduler;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Map;

public class BootCompleteReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            restoreAlarms(context);
        }
    }

    private void restoreAlarms(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("AppScheduler", Context.MODE_PRIVATE);
        Map<String, ?> allPrefs = preferences.getAll();

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        for (String key : allPrefs.keySet()) {
            if (key.startsWith("package_")) {
                String timeKey = key.replace("package_", "");
                String packageName = (String) allPrefs.get(key);
                String message = (String) allPrefs.get("message_" + timeKey);

                try {
                    long alarmTime = Long.parseLong(timeKey);

                    if (alarmTime > System.currentTimeMillis()) {
                        Intent alarmIntent = new Intent(context, AlarmReceiver.class);
                        alarmIntent.putExtra("package", packageName);
                        alarmIntent.putExtra("message", message);

                        PendingIntent pendingIntent = PendingIntent.getBroadcast(context,
                                (int) alarmTime / 1000, alarmIntent,
                                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            if (alarmManager.canScheduleExactAlarms()) {
                                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTime, pendingIntent);
                            }
                        } else {
                            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTime, pendingIntent);
                        }
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
