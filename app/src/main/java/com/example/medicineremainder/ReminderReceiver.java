package com.example.medicineremainder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String medicineName = intent.getStringExtra("medicine");
        String dosage = intent.getStringExtra("dosage");
        int attempt = intent.getIntExtra("attempt", 1); // Default is first attempt

        Intent alarmIntent = new Intent(context, AlarmActivity.class);
        alarmIntent.putExtra("medicine", medicineName);
        alarmIntent.putExtra("dosage", dosage);
        alarmIntent.putExtra("attempt", attempt); // Pass attempt count
        alarmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        context.startActivity(alarmIntent);
    }
}
