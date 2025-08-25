package com.example.medicineremainder;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Button btnAddMedicine;
    DBHelper dbHelper;
    ArrayList<String> medicineList;
    ArrayList<Integer> medicineIds; // ✅ Parallel list for IDs
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        dbHelper = new DBHelper(this);

        // Add new medicine
        btnAddMedicine.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMedicineActivity.class);
            startActivity(intent);
        });

        // Edit medicine on tap
        listView.setOnItemClickListener((parent, view, position, id) -> {
            int medicineId = medicineIds.get(position); // ✅ Get ID for this row
            Intent intent = new Intent(MainActivity.this, EditMedicineActivity.class);
            intent.putExtra("medicine_id", medicineId);
            startActivity(intent);
        });

        // Delete medicine on long press
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            int medicineId = medicineIds.get(position);
            String selectedItem = medicineList.get(position);
            String medicineName = selectedItem.split(" - ")[0];

            // Cancel alarm
            cancelAlarm(medicineId);

            // Delete from DB
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete(DBHelper.TABLE_MEDICINE, DBHelper.COL_ID + "=?", new String[]{String.valueOf(medicineId)});
            Toast.makeText(this, "Deleted: " + medicineName, Toast.LENGTH_SHORT).show();

            // Reload list
            loadMedicines();
            return true;
        });

        loadMedicines();
    }

    private void loadMedicines() {
        medicineList = new ArrayList<>();
        medicineIds = new ArrayList<>(); // ✅ Initialize ID list
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DBHelper.TABLE_MEDICINE, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_NAME));
                String dosage = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_DOSAGE));

                medicineIds.add(id); // ✅ Store ID
                medicineList.add(name + " - " + dosage);
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, medicineList);
        listView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedicines();
    }

    // Cancel alarm for a medicine using ID
    private void cancelAlarm(int medicineId) {
        PendingIntent pi = PendingIntent.getBroadcast(
                this,
                medicineId, // ✅ Use ID as requestCode
                new Intent(this, ReminderReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (am != null) {
            am.cancel(pi);
        }
    }
}
