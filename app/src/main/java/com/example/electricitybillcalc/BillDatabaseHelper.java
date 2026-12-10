package com.example.electricitybillcalc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BillDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "electricity_bills.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_BILLS = "bills";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_FINAL_COST = "final_cost";

    public static class BillRecord {
        public int id;
        public String month;
        public double units;
        public double rebate;
        public double totalCharges;
        public double finalCost;

        public BillRecord(int id, String month, double units, double rebate,
                          double totalCharges, double finalCost) {
            this.id = id;
            this.month = month;
            this.units = units;
            this.rebate = rebate;
            this.totalCharges = totalCharges;
            this.finalCost = finalCost;
        }
    }

    public BillDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT NOT NULL, " +
                COL_UNITS + " REAL NOT NULL, " +
                COL_REBATE + " REAL NOT NULL, " +
                COL_TOTAL_CHARGES + " REAL NOT NULL, " +
                COL_FINAL_COST + " REAL NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    public long insertBill(String month, double units, double rebate,
                           double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST, finalCost);
        long id = db.insert(TABLE_BILLS, null, values);
        db.close();
        return id;
    }

    public List<BillRecord> getAllBills() {
        List<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BILLS, null, null, null, null, null, COL_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                list.add(new BillRecord(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_UNITS)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REBATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public BillRecord getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BILLS, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        BillRecord record = null;
        if (cursor.moveToFirst()) {
            record = new BillRecord(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_UNITS)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REBATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST))
            );
        }
        cursor.close();
        db.close();
        return record;
    }

    public int updateBill(int id, String month, double units, double rebate,
                          double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST, finalCost);
        int rows = db.update(TABLE_BILLS, values, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BILLS, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}