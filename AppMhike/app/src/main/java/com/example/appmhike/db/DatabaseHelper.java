package com.example.appmhike.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "appmhike.db";
    private static final int DATABASE_VERSION = 2;

    // Hikes table
    private static final String TABLE_HIKES = "hikes";
    private static final String COLUMN_HIKE_ID = "id";
    private static final String COLUMN_HIKE_NAME = "name";
    private static final String COLUMN_HIKE_LOCATION = "location";
    private static final String COLUMN_HIKE_DATE = "date";
    private static final String COLUMN_HIKE_PARKING = "parking_available";
    private static final String COLUMN_HIKE_LENGTH = "length";
    private static final String COLUMN_HIKE_DIFFICULTY = "difficulty";
    private static final String COLUMN_HIKE_DESCRIPTION = "description";

    // Observations table
    private static final String TABLE_OBSERVATIONS = "observations";
    private static final String COLUMN_OBS_ID = "id";
    private static final String COLUMN_OBS_HIKE_ID = "hike_id";
    private static final String COLUMN_OBS_OBSERVATION = "observation";
    private static final String COLUMN_OBS_TIME = "time";
    private static final String COLUMN_OBS_COMMENTS = "additional_comments";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createHikesTable = "CREATE TABLE " + TABLE_HIKES + " (" +
                COLUMN_HIKE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_HIKE_NAME + " TEXT NOT NULL, " +
                COLUMN_HIKE_LOCATION + " TEXT NOT NULL, " +
                COLUMN_HIKE_DATE + " TEXT NOT NULL, " +
                COLUMN_HIKE_PARKING + " TEXT NOT NULL, " +
                COLUMN_HIKE_LENGTH + " TEXT NOT NULL, " +
                COLUMN_HIKE_DIFFICULTY + " TEXT NOT NULL, " +
                COLUMN_HIKE_DESCRIPTION + " TEXT" +
                ")";

        String createObservationsTable = "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                COLUMN_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_OBS_HIKE_ID + " INTEGER NOT NULL, " +
                COLUMN_OBS_OBSERVATION + " TEXT NOT NULL, " +
                COLUMN_OBS_TIME + " TEXT NOT NULL, " +
                COLUMN_OBS_COMMENTS + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_OBS_HIKE_ID + ") REFERENCES " + TABLE_HIKES + "(" + COLUMN_HIKE_ID + ")" +
                ")";

        db.execSQL(createHikesTable);
        db.execSQL(createObservationsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        onCreate(db);
    }

    // Hike CRUD operations
    public long addHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HIKE_NAME, hike.getName());
        values.put(COLUMN_HIKE_LOCATION, hike.getLocation());
        values.put(COLUMN_HIKE_DATE, hike.getDate());
        values.put(COLUMN_HIKE_PARKING, hike.getParkingAvailable());
        values.put(COLUMN_HIKE_LENGTH, hike.getLength());
        values.put(COLUMN_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(COLUMN_HIKE_DESCRIPTION, hike.getDescription());

        long id = db.insert(TABLE_HIKES, null, values);
        db.close();
        return id;
    }

    public Hike getHike(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HIKES,
                new String[]{COLUMN_HIKE_ID, COLUMN_HIKE_NAME, COLUMN_HIKE_LOCATION,
                        COLUMN_HIKE_DATE, COLUMN_HIKE_PARKING, COLUMN_HIKE_LENGTH,
                        COLUMN_HIKE_DIFFICULTY, COLUMN_HIKE_DESCRIPTION},
                COLUMN_HIKE_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null, null);

        Hike hike = null;
        if (cursor != null && cursor.moveToFirst()) {
            hike = new Hike();
            hike.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_HIKE_ID)));
            hike.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_NAME)));
            hike.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LOCATION)));
            hike.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DATE)));
            hike.setParkingAvailable(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_PARKING)));
            hike.setLength(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LENGTH)));
            hike.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DIFFICULTY)));
            hike.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DESCRIPTION)));
            cursor.close();
        }
        db.close();
        return hike;
    }

    public List<Hike> getAllHikes() {
        List<Hike> hikeList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_HIKES + " ORDER BY " + COLUMN_HIKE_DATE + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Hike hike = new Hike();
                hike.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_HIKE_ID)));
                hike.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_NAME)));
                hike.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LOCATION)));
                hike.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DATE)));
                hike.setParkingAvailable(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_PARKING)));
                hike.setLength(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LENGTH)));
                hike.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DIFFICULTY)));
                hike.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DESCRIPTION)));
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return hikeList;
    }

    public List<Hike> searchHikesByName(String searchQuery) {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HIKES,
                new String[]{COLUMN_HIKE_ID, COLUMN_HIKE_NAME, COLUMN_HIKE_LOCATION,
                        COLUMN_HIKE_DATE, COLUMN_HIKE_PARKING, COLUMN_HIKE_LENGTH,
                        COLUMN_HIKE_DIFFICULTY, COLUMN_HIKE_DESCRIPTION},
                COLUMN_HIKE_NAME + " LIKE ?",
                new String[]{"%" + searchQuery + "%"},
                null, null, COLUMN_HIKE_NAME + " ASC", null);

        if (cursor.moveToFirst()) {
            do {
                Hike hike = new Hike();
                hike.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_HIKE_ID)));
                hike.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_NAME)));
                hike.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LOCATION)));
                hike.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DATE)));
                hike.setParkingAvailable(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_PARKING)));
                hike.setLength(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LENGTH)));
                hike.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DIFFICULTY)));
                hike.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DESCRIPTION)));
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return hikeList;
    }

    public int updateHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HIKE_NAME, hike.getName());
        values.put(COLUMN_HIKE_LOCATION, hike.getLocation());
        values.put(COLUMN_HIKE_DATE, hike.getDate());
        values.put(COLUMN_HIKE_PARKING, hike.getParkingAvailable());
        values.put(COLUMN_HIKE_LENGTH, hike.getLength());
        values.put(COLUMN_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(COLUMN_HIKE_DESCRIPTION, hike.getDescription());

        int rowsAffected = db.update(TABLE_HIKES, values, COLUMN_HIKE_ID + "=?",
                new String[]{String.valueOf(hike.getId())});
        db.close();
        return rowsAffected;
    }

    public void deleteHike(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Also delete all observations for this hike
        db.delete(TABLE_OBSERVATIONS, COLUMN_OBS_HIKE_ID + "=?", new String[]{String.valueOf(id)});
        db.delete(TABLE_HIKES, COLUMN_HIKE_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteAllHikes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, null, null);
        db.delete(TABLE_HIKES, null, null);
        db.close();
    }

    // Observation CRUD operations
    public long addObservation(Observation observation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_OBS_HIKE_ID, observation.getHikeId());
        values.put(COLUMN_OBS_OBSERVATION, observation.getObservation());
        values.put(COLUMN_OBS_TIME, observation.getTime());
        values.put(COLUMN_OBS_COMMENTS, observation.getAdditionalComments());

        long id = db.insert(TABLE_OBSERVATIONS, null, values);
        db.close();
        return id;
    }

    public Observation getObservation(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                new String[]{COLUMN_OBS_ID, COLUMN_OBS_HIKE_ID, COLUMN_OBS_OBSERVATION,
                        COLUMN_OBS_TIME, COLUMN_OBS_COMMENTS},
                COLUMN_OBS_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null, null);

        Observation observation = null;
        if (cursor != null && cursor.moveToFirst()) {
            observation = new Observation();
            observation.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_ID)));
            observation.setHikeId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID)));
            observation.setObservation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_OBSERVATION)));
            observation.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME)));
            observation.setAdditionalComments(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS)));
            cursor.close();
        }
        db.close();
        return observation;
    }

    public List<Observation> getObservationsForHike(long hikeId) {
        List<Observation> observationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                new String[]{COLUMN_OBS_ID, COLUMN_OBS_HIKE_ID, COLUMN_OBS_OBSERVATION,
                        COLUMN_OBS_TIME, COLUMN_OBS_COMMENTS},
                COLUMN_OBS_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)},
                null, null, COLUMN_OBS_TIME + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Observation observation = new Observation();
                observation.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_ID)));
                observation.setHikeId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID)));
                observation.setObservation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_OBSERVATION)));
                observation.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME)));
                observation.setAdditionalComments(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS)));
                observationList.add(observation);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return observationList;
    }

    public int updateObservation(Observation observation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_OBS_OBSERVATION, observation.getObservation());
        values.put(COLUMN_OBS_TIME, observation.getTime());
        values.put(COLUMN_OBS_COMMENTS, observation.getAdditionalComments());

        int rowsAffected = db.update(TABLE_OBSERVATIONS, values, COLUMN_OBS_ID + "=?",
                new String[]{String.valueOf(observation.getId())});
        db.close();
        return rowsAffected;
    }

    public void deleteObservation(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, COLUMN_OBS_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}

