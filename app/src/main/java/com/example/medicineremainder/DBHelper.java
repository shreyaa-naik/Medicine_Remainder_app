package com.example.medicineremainder;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
public class DBHelper extends SQLiteOpenHelper{
    private static final String DATABASE_NAME = "medicineReminder.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_MEDICINE = "medicine";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DOSAGE = "dosage";
    public static final String COL_FREQUENCY = "frequency"; // e.g., "8:00,14:00,20:00"
    public static final String COL_START_DATE = "start_date"; // stored as string yyyy-MM-dd
    public static final String COL_END_DATE = "end_date";
    public static final String COL_TIME_HOUR = "hour";
    public static final String COL_TIME_MINUTE = "minute";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createMedicineTable = "CREATE TABLE " + TABLE_MEDICINE + "(" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_NAME + " TEXT," +
                COL_DOSAGE + " TEXT," +
                COL_FREQUENCY + " TEXT," +
                COL_START_DATE + " TEXT," +
                COL_END_DATE + " TEXT," +
                COL_TIME_HOUR + " INTEGER," +
                COL_TIME_MINUTE + " INTEGER" +
                ")";
        db.execSQL(createMedicineTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For now simply drop and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINE);
        onCreate(db);
    }

}

