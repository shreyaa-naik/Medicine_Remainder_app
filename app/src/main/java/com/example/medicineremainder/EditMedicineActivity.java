package com.example.medicineremainder;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import java.util.Calendar;

public class EditMedicineActivity extends AppCompatActivity {

    EditText etName, etDosage;
    TimePicker timePicker;
    Button btnUpdate, btnDelete;
    DBHelper dbHelper;
    int medicineId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_medicine);

        etName = findViewById(R.id.etName);
        etDosage = findViewById(R.id.etDosage);
        timePicker = findViewById(R.id.timePicker);
        timePicker.setIs24HourView(true);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        dbHelper = new DBHelper(this);
        medicineId = getIntent().getIntExtra("medicine_id", -1);

        if (medicineId != -1) {
            loadMedicineData(medicineId);
        }

        btnUpdate.setOnClickListener(v -> updateMedicine());

        btnDelete.setOnClickListener(v -> deleteMedicine(medicineId));
    }

    private void loadMedicineData(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DBHelper.TABLE_MEDICINE,
                null,
                DBHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        if (cursor.moveToFirst()) {
            etName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_NAME)));
            etDosage.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_DOSAGE)));

            int hour = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_TIME_HOUR));
            int minute = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_TIME_MINUTE));

            if (Build.VERSION.SDK_INT >= 23) {
                timePicker.setHour(hour);
                timePicker.setMinute(minute);
            } else {
                timePicker.setCurrentHour(hour);
                timePicker.setCurrentMinute(minute);
            }
        }
        cursor.close();
    }

    private void updateMedicine() {
        String newName = etName.getText().toString().trim();
        String newDosage = etDosage.getText().toString().trim();

        int hour, minute;
        if (Build.VERSION.SDK_INT >= 23) {
            hour = timePicker.getHour();
            minute = timePicker.getMinute();
        } else {
            hour = timePicker.getCurrentHour();
            minute = timePicker.getCurrentMinute();
        }

        if (newName.isEmpty() || newDosage.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COL_NAME, newName);
        values.put(DBHelper.COL_DOSAGE, newDosage);
        values.put(DBHelper.COL_TIME_HOUR, hour);
        values.put(DBHelper.COL_TIME_MINUTE, minute);

        db.update(DBHelper.TABLE_MEDICINE, values, DBHelper.COL_ID + "=?",
                new String[]{String.valueOf(medicineId)});

        cancelAlarm(medicineId);
        scheduleAlarm(medicineId, newName, newDosage, hour, minute);

        Toast.makeText(this, "Updated successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void deleteMedicine(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DBHelper.TABLE_MEDICINE, DBHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
        cancelAlarm(id);
        Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void cancelAlarm(int id) {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                this, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        if (am != null) am.cancel(pi);
    }

    private void scheduleAlarm(int id, String name, String dosage, int hour, int minute) {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!am.canScheduleExactAlarms()) {
                Toast.makeText(this, "Please allow exact alarms in system settings", Toast.LENGTH_LONG).show();
                return;
            }
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("medicine", name);
        intent.putExtra("dosage", dosage);
        intent.putExtra("id", id);

        PendingIntent pi = PendingIntent.getBroadcast(
                this, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        if (c.getTimeInMillis() < System.currentTimeMillis()) {
            c.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (am != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);
            }
        }
    }
}
