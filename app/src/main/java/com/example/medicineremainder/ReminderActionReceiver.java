package com.example.medicineremainder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.Toast;

public class ReminderActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String medicine = intent.getStringExtra("medicine");
        String action = intent.getAction();

        if ("TAKEN_ACTION".equals(action)) {
            Toast.makeText(context, "Marked " + medicine + " as taken.", Toast.LENGTH_SHORT).show();
            // TODO: Update DB to mark dose taken if needed
        } else if ("SNOOZE_ACTION".equals(action)) {
            Toast.makeText(context, "Snoozed " + medicine + " for 10 minutes.", Toast.LENGTH_SHORT).show();

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Intent i = new Intent(context, ReminderReceiver.class);
            i.putExtra("medicine", medicine);
            // Add dosage or other extras if needed

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    0,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            long triggerAt = System.currentTimeMillis() + (10 * 60 * 1000); // 10 minutes from now

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12+
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // API 23 to 30
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else {
                // API 21-22
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            }
        }
    }
}
