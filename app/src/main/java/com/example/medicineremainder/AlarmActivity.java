package com.example.medicineremainder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AlarmActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean acknowledged = false;
    private int alarmAttempt = 1; // Tracks first/second attempt

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm);

        String medicine = getIntent().getStringExtra("medicine");
        String dosage = getIntent().getStringExtra("dosage");
        alarmAttempt = getIntent().getIntExtra("attempt", 1);

        TextView tvInfo = findViewById(R.id.tvInfo);
        tvInfo.setText(getString(R.string.medicine_reminder, medicine, dosage, alarmAttempt));

        Button btnStop = findViewById(R.id.btnStop);
        btnStop.setOnClickListener(v -> stopAlarm());

        // Play alarm sound
        mediaPlayer = MediaPlayer.create(this, R.raw.alarm_sound);
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        }

        // Wait and retry if not acknowledged
        handler.postDelayed(() -> {
            if (!acknowledged && alarmAttempt < 2) { // Only retry once
                scheduleRetry(medicine, dosage, alarmAttempt + 1);
            }
            stopAlarm();
        }, 30_000); // 30 seconds for user to respond before retry
    }

    private void stopAlarm() {
        acknowledged = true;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (IllegalStateException e) {
                Log.w("AlarmActivity", "Tried to stop MediaPlayer in invalid state", e);
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        finish();
    }

    private void scheduleRetry(String medicine, String dosage, int nextAttempt) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("medicine", medicine);
        intent.putExtra("dosage", dosage);
        intent.putExtra("attempt", nextAttempt);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                1000 + nextAttempt, // Unique request code for each attempt
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long triggerTime = System.currentTimeMillis() + (5 * 60 * 1000); // 5 mins later

        if (alarmManager != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                        );
                    } else {
                        Log.e("AlarmActivity", "Exact alarm permission not granted");
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                    );
                } else {
                    alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                    );
                }
            } catch (SecurityException e) {
                Log.e("AlarmActivity", "Exact alarm scheduling failed", e);
            }
        }
    }
}
