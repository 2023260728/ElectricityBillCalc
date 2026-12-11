package com.example.electricitybillcalc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BillDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity_bills.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_MONTH = "month";
    public static final String COLUMN_UNITS = "units";
    public static final String COLUMN_REBATE = "rebate";
    public static final String COLUMN_TOTAL_CHARGES = "total_charges";
    public static final String COLUMN_FINAL_COST = "final_cost";

    public static class BillRecord {
        public int id;
        public String month;
        public double units;
        public int rebate;
        public double totalCharges;
        public double finalCost;

        public BillRecord(int id, String month, double units, int rebate, double totalCharges, double finalCost) {
            this.id = id;
            this.month = month;
            this.units = units;
            this.rebate = rebate;
            this.totalCharges = totalCharges;
            this.finalCost = finalCost;
        }
    }

    public BillDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_MONTH + " TEXT, " +
                COLUMN_UNITS + " REAL, " +
                COLUMN_REBATE + " INTEGER, " +
                COLUMN_TOTAL_CHARGES + " REAL, " +
                COLUMN_FINAL_COST + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    public long insertBill(String month, double units, int rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MONTH, month);
        values.put(COLUMN_UNITS, units);
        values.put(COLUMN_REBATE, rebate);
        values.put(COLUMN_TOTAL_CHARGES, totalCharges);
        values.put(COLUMN_FINAL_COST, finalCost);
        return db.insert(TABLE_BILLS, null, values);
    }

    public BillRecord getBillByMonth(String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_BILLS,
                null,
                COLUMN_MONTH + " = ?",
                new String[]{month},
                null,
                null,
                COLUMN_ID + " ASC",
                "1"
        );

        BillRecord record = null;
        if (cursor.moveToFirst()) {
            record = new BillRecord(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MONTH)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_UNITS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REBATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_CHARGES)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_FINAL_COST))
            );
        }
        cursor.close();
        return record;
    }

    public void saveOrCombineMonthlyBill(String month, double combinedUnits, int rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_MONTH, month);
            values.put(COLUMN_UNITS, combinedUnits);
            values.put(COLUMN_REBATE, rebate);
            values.put(COLUMN_TOTAL_CHARGES, totalCharges);
            values.put(COLUMN_FINAL_COST, finalCost);

            BillRecord existing = getBillByMonth(month);
            if (existing != null) {
                db.update(TABLE_BILLS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(existing.id)});
                db.delete(
                        TABLE_BILLS,
                        COLUMN_MONTH + " = ? AND " + COLUMN_ID + " != ?",
                        new String[]{month, String.valueOf(existing.id)}
                );
            } else {
                db.insert(TABLE_BILLS, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<BillRecord> getAllBills() {
        List<BillRecord> bills = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COLUMN_ID + " ASC"
        );

        if (cursor.moveToFirst()) {
            do {
                bills.add(new BillRecord(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MONTH)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_UNITS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REBATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_CHARGES)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_FINAL_COST))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bills;
    }

    public BillRecord getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_BILLS,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        BillRecord record = null;
        if (cursor.moveToFirst()) {
            record = new BillRecord(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MONTH)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_UNITS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REBATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_CHARGES)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_FINAL_COST))
            );
        }
        cursor.close();
        return record;
    }

    public int updateBill(int id, String month, double units, int rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MONTH, month);
        values.put(COLUMN_UNITS, units);
        values.put(COLUMN_REBATE, rebate);
        values.put(COLUMN_TOTAL_CHARGES, totalCharges);
        values.put(COLUMN_FINAL_COST, finalCost);
        return db.update(TABLE_BILLS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BILLS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }
}