package com.example.medicineremainder;

import androidx.appcompat.app.AppCompatActivity;


import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.TimePickerDialog;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;



public class AddMedicineActivity extends AppCompatActivity {
    EditText etName, etDosage, etFrequency;
    TextView tvStartDate, tvEndDate;
    Button btnSave;
    DBHelper dbHelper;

    Calendar startCal, endCal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        etName = findViewById(R.id.etName);
        etDosage = findViewById(R.id.etDosage);
        etFrequency = findViewById(R.id.etFrequency);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        btnSave = findViewById(R.id.btnSave);

        dbHelper = new DBHelper(this);
        startCal = Calendar.getInstance();
        endCal = Calendar.getInstance();

        createNotificationChannel();

        // Time picker for frequency with AM/PM
        etFrequency.setFocusable(false);
        etFrequency.setOnClickListener(v -> {
            TimePickerDialog timePicker = new TimePickerDialog(
                    AddMedicineActivity.this,
                    (view, hourOfDay, minute) -> {
                        int displayHour = hourOfDay % 12;
                        if (displayHour == 0) displayHour = 12;
                        String amPm = (hourOfDay < 12) ? "AM" : "PM";

                        String timeStr = String.format(Locale.getDefault(),
                                "%02d:%02d %s", displayHour, minute, amPm);

                        String currentText = etFrequency.getText().toString();
                        if (TextUtils.isEmpty(currentText)) {
                            etFrequency.setText(timeStr);
                        } else {
                            etFrequency.setText(getString(R.string.frequency_combined, currentText, timeStr));
                        }
                    },
                    12, 0, false // false → show AM/PM
            );
            timePicker.show();
        });

        // Start date picker
        tvStartDate.setOnClickListener(v -> new DatePickerDialog(
                AddMedicineActivity.this,
                (view, year, month, dayOfMonth) -> {
                    String dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                            year, month + 1, dayOfMonth);
                    tvStartDate.setText(dateStr);
                },
                startCal.get(Calendar.YEAR),
                startCal.get(Calendar.MONTH),
                startCal.get(Calendar.DAY_OF_MONTH)
        ).show());

        // End date picker
        tvEndDate.setOnClickListener(v -> new DatePickerDialog(
                AddMedicineActivity.this,
                (view, year, month, dayOfMonth) -> {
                    String dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                            year, month + 1, dayOfMonth);
                    tvEndDate.setText(dateStr);
                },
                endCal.get(Calendar.YEAR),
                endCal.get(Calendar.MONTH),
                endCal.get(Calendar.DAY_OF_MONTH)
        ).show());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String dosage = etDosage.getText().toString().trim();
            String frequency = etFrequency.getText().toString().trim();
            String startDate = tvStartDate.getText().toString().trim();
            String endDate = tvEndDate.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(dosage) ||
                    TextUtils.isEmpty(frequency) || TextUtils.isEmpty(startDate) || TextUtils.isEmpty(endDate)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(DBHelper.COL_NAME, name);
            cv.put(DBHelper.COL_DOSAGE, dosage);
            cv.put(DBHelper.COL_FREQUENCY, frequency);
            cv.put(DBHelper.COL_START_DATE, startDate);
            cv.put(DBHelper.COL_END_DATE, endDate);

            long rowId = db.insert(DBHelper.TABLE_MEDICINE, null, cv);
            if (rowId != -1) {
                Toast.makeText(this, "Medicine saved", Toast.LENGTH_SHORT).show();
                scheduleAlarms(name, dosage, frequency, startDate, endDate);
                finish();
            } else {
                Toast.makeText(this, "Error saving medicine", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void scheduleAlarms(String name, String dosage, String frequency, String startDate, String endDate) {
        String[] times = frequency.split(",");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        try {
            Date start = dateFormat.parse(startDate);
            Date end = dateFormat.parse(endDate);

            if (start == null || end == null) {
                Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar startCal = Calendar.getInstance();
            startCal.setTime(start);

            Calendar endCal = Calendar.getInstance();
            endCal.setTime(end);

            Calendar currentCal = (Calendar) startCal.clone();
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            boolean canScheduleExactAlarms = true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager != null) {
                    canScheduleExactAlarms = alarmManager.canScheduleExactAlarms();
                }
            }

            while (!currentCal.after(endCal)) {
                for (String timeStr : times) {
                    timeStr = timeStr.trim();
                    if (TextUtils.isEmpty(timeStr)) continue;

                    // Parse AM/PM format
                    String[] parts = timeStr.split(" ");
                    if (parts.length != 2) continue;
                    String[] hm = parts[0].split(":");
                    if (hm.length != 2) continue;

                    int hour, minute;
                    try {
                        hour = Integer.parseInt(hm[0]);
                        minute = Integer.parseInt(hm[1]);
                        if (parts[1].equalsIgnoreCase("PM") && hour != 12) hour += 12;
                        if (parts[1].equalsIgnoreCase("AM") && hour == 12) hour = 0;
                    } catch (NumberFormatException e) {
                        continue;
                    }

                    Calendar alarmCal = (Calendar) currentCal.clone();
                    alarmCal.set(Calendar.HOUR_OF_DAY, hour);
                    alarmCal.set(Calendar.MINUTE, minute);
                    alarmCal.set(Calendar.SECOND, 0);

                    if (alarmCal.getTimeInMillis() > System.currentTimeMillis()) {
                        // Schedule first attempt
                        scheduleAttempt(alarmManager, alarmCal.getTimeInMillis(),
                                name, dosage, 1, canScheduleExactAlarms);
                    }
                }
                currentCal.add(Calendar.DATE, 1);
            }
        } catch (Exception e) {
            Log.e("AddMedicineActivity", "Error scheduling alarms", e);
        }
    }

    private void scheduleAttempt(AlarmManager alarmManager, long triggerTime,
                                 String name, String dosage, int attempt, boolean canExact) {
        if (alarmManager == null) return;
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("medicine", name);
        intent.putExtra("dosage", dosage);
        intent.putExtra("attempt", attempt);

        int requestCode = (int) (triggerTime / 1000) + attempt;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, requestCode,
                intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            if (!canExact) {
                Toast.makeText(this, "Exact alarm permission denied. Alarm may be late.", Toast.LENGTH_LONG).show();
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            }

            // If this is first or second attempt, schedule the retry
            if (attempt < 3) {
                long retryTime = triggerTime + (5 * 60 * 1000); // 5 min later
                scheduleAttempt(alarmManager, retryTime, name, dosage, attempt + 1, canExact);
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Cannot schedule exact alarm: permission required", Toast.LENGTH_LONG).show();
            Log.e("AddMedicineActivity", "Exact alarm scheduling not permitted", e);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "med_channel",
                    "Medicine Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for medicine reminders");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}