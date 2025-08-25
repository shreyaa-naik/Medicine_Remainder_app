package com.example.medicineremainder;


import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.util.Locale;

public class Utils {
    public static void showCountdownNotification(Context context, String medicineName, long triggerTime, int id) {
        long diffMillis = triggerTime - System.currentTimeMillis();
        long hours = diffMillis / (1000 * 60 * 60);
        long minutes = (diffMillis / (1000 * 60)) % 60;

        String contentText = String.format(Locale.getDefault(),
                "Next dose in %d hours %d minutes", hours, minutes);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "med_channel")
                .setSmallIcon(R.drawable.ic_launcher_foreground) // change if you add ic_medicine
                .setContentTitle(medicineName)
                .setContentText(contentText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // Check for notification permission on Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return; // Skip if permission not granted
            }
        }

        NotificationManagerCompat.from(context).notify(id, builder.build());
    }
}
