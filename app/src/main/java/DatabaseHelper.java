package com.example.individualassignment;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

    public class DatabaseHelper extends SQLiteOpenHelper {

        private static final String DATABASE_NAME = "ElectricityDB";
        private static final int DATABASE_VERSION = 1;

        public static final String TABLE_NAME = "bills";
        public static final String COL_ID = "id";
        public static final String COL_MONTH = "month";
        public static final String COL_UNITS = "units";
        public static final String COL_REBATE = "rebate";
        public static final String COL_TOTAL_CHARGES = "total_charges";
        public static final String COL_FINAL_COST = "final_cost";

        public DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MONTH + " TEXT, " +
                    COL_UNITS + " REAL, " +
                    COL_REBATE + " REAL, " +
                    COL_TOTAL_CHARGES + " REAL, " +
                    COL_FINAL_COST + " REAL)";
            db.execSQL(createTable);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
            onCreate(db);
        }

        public boolean insertData(String month, double units, double rebate, double totalCharges, double finalCost) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_MONTH, month);
            contentValues.put(COL_UNITS, units);
            contentValues.put(COL_REBATE, rebate);
            contentValues.put(COL_TOTAL_CHARGES, totalCharges);
            contentValues.put(COL_FINAL_COST, finalCost);
            long result = db.insert(TABLE_NAME, null, contentValues);
            return result != -1;
        }

        public Cursor getAllData() {
            SQLiteDatabase db = this.getWritableDatabase();
            return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
        }

        public boolean updateData(String id, String month, double units, double rebate, double totalCharges, double finalCost) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_MONTH, month);
            contentValues.put(COL_UNITS, units);
            contentValues.put(COL_REBATE, rebate);
            contentValues.put(COL_TOTAL_CHARGES, totalCharges);
            contentValues.put(COL_FINAL_COST, finalCost);
            db.update(TABLE_NAME, contentValues, "id = ?", new String[]{id});
            return true;
        }

        public Integer deleteData(String id) {
            SQLiteDatabase db = this.getWritableDatabase();
            return db.delete(TABLE_NAME, "id = ?", new String[]{id});
        }
    }
