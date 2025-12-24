package com.example.laptop.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


import java.util.ArrayList;
import java.util.List;
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "pc.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_LAPTOP = "laptop";
    private static final String COLUMN_LAPTOP_ID = "id";
    private static final String COLUMN_MANUFACTOR = "manufactor";
    private static final String COLUMN_SCREENSIZE = "screensize";
    private static final String COLUMN_COLORS = "colors";
    private static final String COLUMN_OS = "OS";
    private static final String COLUMN_TOUCHSCREEN = "touchscreen";
    private static final String COLUMN_WEIGHT = "weight";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createLaptopTable = "CREATE TABLE " + TABLE_LAPTOP + " (" +
                COLUMN_LAPTOP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_MANUFACTOR + " TEXT NOT NULL, " +
                COLUMN_SCREENSIZE + " TEXT NOT NULL, " +
                COLUMN_COLORS + " TEXT NOT NULL, " +
                COLUMN_OS + " TEXT NOT NULL, " +
                COLUMN_TOUCHSCREEN + " TEXT NOT NULL, " +
                COLUMN_WEIGHT + " TEXT NOT NULL, " +
                ")";
        db.execSQL(createLaptopTable);
    }
