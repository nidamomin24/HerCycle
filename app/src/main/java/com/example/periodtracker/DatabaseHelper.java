package com.example.periodtracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Database Name
    private static final String DATABASE_NAME = "PeriodTrackerDB";

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_PERIODS = "periods";
    private static final String TABLE_SYMPTOMS = "symptoms";
    private static final String TABLE_EXERCISES = "exercises";
    private static final String TABLE_DIET = "diet";

    // Common Column Names
    private static final String KEY_ID = "id";
    private static final String KEY_CREATED_AT = "created_at";

    // USERS Table - column names
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_NAME = "name";
    private static final String KEY_AGE = "age";
    private static final String KEY_CYCLE_LENGTH = "cycle_length";
    private static final String KEY_PERIOD_LENGTH = "period_length";

    // PERIODS Table - column names
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_START_DATE = "start_date";
    private static final String KEY_END_DATE = "end_date";
    private static final String KEY_NEXT_PERIOD = "next_period";

    // SYMPTOMS Table - column names
    private static final String KEY_DATE = "date";
    private static final String KEY_MOOD_SWINGS = "mood_swings";
    private static final String KEY_CRAMPS = "cramps";
    private static final String KEY_FATIGUE = "fatigue";
    private static final String KEY_HEADACHE = "headache";
    private static final String KEY_BLOATING = "bloating";
    private static final String KEY_ACNE = "acne";
    private static final String KEY_OTHER_SYMPTOMS = "other_symptoms";

    // EXERCISES Table - column names
    private static final String KEY_EXERCISE_NAME = "exercise_name";
    private static final String KEY_PHASE = "phase";
    private static final String KEY_DURATION = "duration";
    private static final String KEY_DESCRIPTION = "description";

    // DIET Table - column names
    private static final String KEY_FOOD_NAME = "food_name";
    private static final String KEY_BENEFITS = "benefits";
    private static final String KEY_CATEGORY = "category";

    // Log tag
    private static final String TAG = "DatabaseHelper";

    // Table Create Statements

    // Users table create statement
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_EMAIL + " TEXT UNIQUE,"
            + KEY_PASSWORD + " TEXT,"
            + KEY_NAME + " TEXT,"
            + KEY_AGE + " INTEGER,"
            + KEY_CYCLE_LENGTH + " INTEGER DEFAULT 28,"
            + KEY_PERIOD_LENGTH + " INTEGER DEFAULT 5,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Periods table create statement
    private static final String CREATE_TABLE_PERIODS = "CREATE TABLE " + TABLE_PERIODS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USER_ID + " INTEGER,"
            + KEY_START_DATE + " TEXT,"
            + KEY_END_DATE + " TEXT,"
            + KEY_NEXT_PERIOD + " TEXT,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Symptoms table create statement
    private static final String CREATE_TABLE_SYMPTOMS = "CREATE TABLE " + TABLE_SYMPTOMS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USER_ID + " INTEGER,"
            + KEY_DATE + " TEXT,"
            + KEY_MOOD_SWINGS + " INTEGER DEFAULT 0,"
            + KEY_CRAMPS + " INTEGER DEFAULT 0,"
            + KEY_FATIGUE + " INTEGER DEFAULT 0,"
            + KEY_HEADACHE + " INTEGER DEFAULT 0,"
            + KEY_BLOATING + " INTEGER DEFAULT 0,"
            + KEY_ACNE + " INTEGER DEFAULT 0,"
            + KEY_OTHER_SYMPTOMS + " TEXT,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Exercises table create statement
    private static final String CREATE_TABLE_EXERCISES = "CREATE TABLE " + TABLE_EXERCISES + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_PHASE + " TEXT,"
            + KEY_EXERCISE_NAME + " TEXT,"
            + KEY_DURATION + " TEXT,"
            + KEY_DESCRIPTION + " TEXT,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Diet table create statement
    private static final String CREATE_TABLE_DIET = "CREATE TABLE " + TABLE_DIET + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_PHASE + " TEXT,"
            + KEY_FOOD_NAME + " TEXT,"
            + KEY_CATEGORY + " TEXT,"
            + KEY_BENEFITS + " TEXT,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creating tables
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PERIODS);
        db.execSQL(CREATE_TABLE_SYMPTOMS);
        db.execSQL(CREATE_TABLE_EXERCISES);
        db.execSQL(CREATE_TABLE_DIET);

        // Insert default exercises
        insertDefaultExercises(db);

        // Insert default diet recommendations
        insertDefaultDiet(db);

        Log.d(TAG, "Database created successfully");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PERIODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SYMPTOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXERCISES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DIET);

        // Create tables again
        onCreate(db);
        Log.d(TAG, "Database upgraded from " + oldVersion + " to " + newVersion);
    }

    // ===================== USER METHODS =====================

    public long addUser(String email, String password, String name, int age) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_EMAIL, email);
        values.put(KEY_PASSWORD, password);
        values.put(KEY_NAME, name);
        values.put(KEY_AGE, age);

        // Insert row
        long id = -1;
        try {
            id = db.insert(TABLE_USERS, null, values);
            Log.d(TAG, "User added with ID: " + id);
        } catch (Exception e) {
            Log.e(TAG, "Error adding user: " + e.getMessage());
        } finally {
            db.close();
        }
        return id;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean exists = false;

        try {
            String[] columns = {KEY_ID};
            String selection = KEY_EMAIL + " = ?" + " AND " + KEY_PASSWORD + " = ?";
            String[] selectionArgs = {email, password};

            Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs,
                    null, null, null);

            exists = cursor.getCount() > 0;
            cursor.close();
            Log.d(TAG, "User check: " + email + " exists: " + exists);
        } catch (Exception e) {
            Log.e(TAG, "Error checking user: " + e.getMessage());
        } finally {
            db.close();
        }

        return exists;
    }

    public long getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        long userId = -1;

        try {
            String[] columns = {KEY_ID};
            String selection = KEY_EMAIL + " = ?";
            String[] selectionArgs = {email};

            Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs,
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndex(KEY_ID);
                if (columnIndex != -1) {
                    userId = cursor.getLong(columnIndex);
                }
            }

            if (cursor != null) {
                cursor.close();
            }
            Log.d(TAG, "User ID for " + email + ": " + userId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting user ID: " + e.getMessage());
        } finally {
            db.close();
        }
        return userId;
    }

    // ===================== PERIOD METHODS =====================

    public long addPeriod(long userId, String startDate, String endDate, String nextPeriod) {
        SQLiteDatabase db = this.getWritableDatabase();
        long id = -1;

        try {
            ContentValues values = new ContentValues();
            values.put(KEY_USER_ID, userId);
            values.put(KEY_START_DATE, startDate);
            values.put(KEY_END_DATE, endDate);
            values.put(KEY_NEXT_PERIOD, nextPeriod);

            id = db.insert(TABLE_PERIODS, null, values);
            Log.d(TAG, "Period added with ID: " + id);
        } catch (Exception e) {
            Log.e(TAG, "Error adding period: " + e.getMessage());
        } finally {
            db.close();
        }
        return id;
    }

    public String getLastPeriodDate(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String lastPeriod = null;

        try {
            String[] columns = {KEY_START_DATE};
            String selection = KEY_USER_ID + " = ?";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = KEY_CREATED_AT + " DESC";
            String limit = "1";

            Cursor cursor = db.query(TABLE_PERIODS, columns, selection, selectionArgs,
                    null, null, orderBy, limit);

            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndex(KEY_START_DATE);
                if (columnIndex != -1) {
                    lastPeriod = cursor.getString(columnIndex);
                }
            }

            if (cursor != null) {
                cursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting last period: " + e.getMessage());
        } finally {
            db.close();
        }
        return lastPeriod;
    }

    // ===================== SYMPTOM METHODS =====================

    public long addSymptom(long userId, String date, boolean moodSwings, boolean cramps,
                           boolean fatigue, boolean headache, boolean bloating,
                           boolean acne, String otherSymptoms) {
        SQLiteDatabase db = this.getWritableDatabase();
        long id = -1;

        try {
            ContentValues values = new ContentValues();
            values.put(KEY_USER_ID, userId);
            values.put(KEY_DATE, date);
            values.put(KEY_MOOD_SWINGS, moodSwings ? 1 : 0);
            values.put(KEY_CRAMPS, cramps ? 1 : 0);
            values.put(KEY_FATIGUE, fatigue ? 1 : 0);
            values.put(KEY_HEADACHE, headache ? 1 : 0);
            values.put(KEY_BLOATING, bloating ? 1 : 0);
            values.put(KEY_ACNE, acne ? 1 : 0);
            values.put(KEY_OTHER_SYMPTOMS, otherSymptoms);

            // Insert or replace if exists for same user and date
            id = db.insertWithOnConflict(TABLE_SYMPTOMS, null, values,
                    SQLiteDatabase.CONFLICT_REPLACE);
            Log.d(TAG, "Symptom added with ID: " + id);
        } catch (Exception e) {
            Log.e(TAG, "Error adding symptom: " + e.getMessage());
        } finally {
            db.close();
        }
        return id;
    }

    public List<String> getSymptomHistory(long userId, int limit) {
        List<String> history = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String[] columns = {KEY_DATE, KEY_MOOD_SWINGS, KEY_CRAMPS, KEY_FATIGUE,
                    KEY_HEADACHE, KEY_BLOATING, KEY_ACNE, KEY_OTHER_SYMPTOMS};
            String selection = KEY_USER_ID + " = ?";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = KEY_DATE + " DESC";
            String limitStr = String.valueOf(limit);

            Cursor cursor = db.query(TABLE_SYMPTOMS, columns, selection, selectionArgs,
                    null, null, orderBy, limitStr);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    StringBuilder symptomEntry = new StringBuilder();

                    // Get date
                    int dateIndex = cursor.getColumnIndex(KEY_DATE);
                    if (dateIndex != -1) {
                        symptomEntry.append("Date: ").append(cursor.getString(dateIndex)).append("\nSymptoms: ");
                    }

                    // Check each symptom
                    String[] symptomColumns = {
                            KEY_MOOD_SWINGS, KEY_CRAMPS, KEY_FATIGUE,
                            KEY_HEADACHE, KEY_BLOATING, KEY_ACNE
                    };

                    String[] symptomNames = {
                            "Mood Swings", "Cramps", "Fatigue",
                            "Headache", "Bloating", "Acne"
                    };

                    for (int i = 0; i < symptomColumns.length; i++) {
                        int columnIndex = cursor.getColumnIndex(symptomColumns[i]);
                        if (columnIndex != -1 && cursor.getInt(columnIndex) == 1) {
                            symptomEntry.append(symptomNames[i]).append(", ");
                        }
                    }

                    // Get other symptoms
                    int otherIndex = cursor.getColumnIndex(KEY_OTHER_SYMPTOMS);
                    if (otherIndex != -1) {
                        String other = cursor.getString(otherIndex);
                        if (other != null && !other.isEmpty()) {
                            symptomEntry.append(other);
                        }
                    }

                    history.add(symptomEntry.toString());
                } while (cursor.moveToNext());
            }

            if (cursor != null) {
                cursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting symptom history: " + e.getMessage());
        } finally {
            db.close();
        }
        return history;
    }

    // ===================== EXERCISE METHODS =====================

    private void insertDefaultExercises(SQLiteDatabase db) {
        try {
            // Menstrual Phase Exercises
            addExercise(db, "Menstrual", "Gentle Yoga", "20 mins", "Relaxing stretches to ease cramps");
            addExercise(db, "Menstrual", "Walking", "30 mins", "Light cardio to improve mood");
            addExercise(db, "Menstrual", "Stretching", "15 mins", "Improve flexibility and reduce tension");

            // Follicular Phase Exercises
            addExercise(db, "Follicular", "Strength Training", "45 mins", "Build muscle with weights");
            addExercise(db, "Follicular", "Cardio", "30 mins", "Running, cycling, or swimming");
            addExercise(db, "Follicular", "HIIT", "20 mins", "High-intensity interval training");

            // Ovulation Phase Exercises
            addExercise(db, "Ovulation", "Weight Lifting", "60 mins", "Heavy lifting for strength");
            addExercise(db, "Ovulation", "Sports", "60 mins", "Tennis, basketball, or soccer");
            addExercise(db, "Ovulation", "Dance Workout", "45 mins", "Fun cardio with music");

            // Luteal Phase Exercises
            addExercise(db, "Luteal", "Moderate Cardio", "40 mins", "Steady pace running or cycling");
            addExercise(db, "Luteal", "Yoga", "30 mins", "Focus on relaxation and balance");
            addExercise(db, "Luteal", "Swimming", "45 mins", "Low-impact full body workout");

            Log.d(TAG, "Default exercises inserted");
        } catch (Exception e) {
            Log.e(TAG, "Error inserting default exercises: " + e.getMessage());
        }
    }

    private void addExercise(SQLiteDatabase db, String phase, String name, String duration, String description) {
        try {
            ContentValues values = new ContentValues();
            values.put(KEY_PHASE, phase);
            values.put(KEY_EXERCISE_NAME, name);
            values.put(KEY_DURATION, duration);
            values.put(KEY_DESCRIPTION, description);
            db.insert(TABLE_EXERCISES, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error adding exercise: " + e.getMessage());
        }
    }

    public List<String> getExercisesByPhase(String phase) {
        List<String> exercises = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String[] columns = {KEY_EXERCISE_NAME, KEY_DURATION, KEY_DESCRIPTION};
            String selection = KEY_PHASE + " = ?";
            String[] selectionArgs = {phase};

            Cursor cursor = db.query(TABLE_EXERCISES, columns, selection, selectionArgs,
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    StringBuilder exercise = new StringBuilder("• ");

                    int nameIndex = cursor.getColumnIndex(KEY_EXERCISE_NAME);
                    int durationIndex = cursor.getColumnIndex(KEY_DURATION);
                    int descIndex = cursor.getColumnIndex(KEY_DESCRIPTION);

                    if (nameIndex != -1) {
                        exercise.append(cursor.getString(nameIndex));
                    }

                    if (durationIndex != -1) {
                        exercise.append(" (").append(cursor.getString(durationIndex)).append(")");
                    }

                    if (descIndex != -1) {
                        exercise.append("\n  ").append(cursor.getString(descIndex));
                    }

                    exercises.add(exercise.toString());
                } while (cursor.moveToNext());
            }

            if (cursor != null) {
                cursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting exercises: " + e.getMessage());
        } finally {
            db.close();
        }
        return exercises;
    }

    // ===================== DIET METHODS =====================

    private void insertDefaultDiet(SQLiteDatabase db) {
        try {
            // Menstrual Phase Foods
            addDietItem(db, "Menstrual", "Leafy Greens", "Vegetables", "Rich in iron to replace blood loss");
            addDietItem(db, "Menstrual", "Red Meat", "Protein", "High in iron and zinc");
            addDietItem(db, "Menstrual", "Dark Chocolate", "Snack", "Magnesium for cramps and mood");

            // Follicular Phase Foods
            addDietItem(db, "Follicular", "Fresh Vegetables", "Vegetables", "Support estrogen production");
            addDietItem(db, "Follicular", "Lean Protein", "Protein", "Chicken, fish, tofu for energy");
            addDietItem(db, "Follicular", "Whole Grains", "Carbs", "Sustained energy for workouts");

            // Ovulation Phase Foods
            addDietItem(db, "Ovulation", "Fatty Fish", "Protein", "Omega-3 for hormone balance");
            addDietItem(db, "Ovulation", "Avocado", "Healthy Fats", "Supports hormone production");
            addDietItem(db, "Ovulation", "Berries", "Fruits", "Antioxidants for energy");

            // Luteal Phase Foods
            addDietItem(db, "Luteal", "Complex Carbs", "Carbs", "Reduces PMS cravings");
            addDietItem(db, "Luteal", "Nuts & Seeds", "Healthy Fats", "Magnesium for mood swings");
            addDietItem(db, "Luteal", "Bananas", "Fruits", "Potassium to reduce bloating");

            Log.d(TAG, "Default diet items inserted");
        } catch (Exception e) {
            Log.e(TAG, "Error inserting default diet: " + e.getMessage());
        }
    }

    private void addDietItem(SQLiteDatabase db, String phase, String name, String category, String benefits) {
        try {
            ContentValues values = new ContentValues();
            values.put(KEY_PHASE, phase);
            values.put(KEY_FOOD_NAME, name);
            values.put(KEY_CATEGORY, category);
            values.put(KEY_BENEFITS, benefits);
            db.insert(TABLE_DIET, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error adding diet item: " + e.getMessage());
        }
    }

    public List<String> getDietByPhase(String phase) {
        List<String> dietItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String[] columns = {KEY_FOOD_NAME, KEY_CATEGORY, KEY_BENEFITS};
            String selection = KEY_PHASE + " = ?";
            String[] selectionArgs = {phase};

            Cursor cursor = db.query(TABLE_DIET, columns, selection, selectionArgs,
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    StringBuilder dietItem = new StringBuilder("• ");

                    int nameIndex = cursor.getColumnIndex(KEY_FOOD_NAME);
                    int categoryIndex = cursor.getColumnIndex(KEY_CATEGORY);
                    int benefitsIndex = cursor.getColumnIndex(KEY_BENEFITS);

                    if (nameIndex != -1) {
                        dietItem.append(cursor.getString(nameIndex));
                    }

                    if (categoryIndex != -1) {
                        dietItem.append(" (").append(cursor.getString(categoryIndex)).append(")");
                    }

                    if (benefitsIndex != -1) {
                        dietItem.append("\n  ").append(cursor.getString(benefitsIndex));
                    }

                    dietItems.add(dietItem.toString());
                } while (cursor.moveToNext());
            }

            if (cursor != null) {
                cursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting diet: " + e.getMessage());
        } finally {
            db.close();
        }
        return dietItems;
    }

    // ===================== HELPER METHODS =====================

    public void clearAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_USERS, null, null);
            db.delete(TABLE_PERIODS, null, null);
            db.delete(TABLE_SYMPTOMS, null, null);
            Log.d(TAG, "All data cleared");
        } catch (Exception e) {
            Log.e(TAG, "Error clearing data: " + e.getMessage());
        } finally {
            db.close();
        }
    }

    public int getUserCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;

        try {
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null);
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            if (cursor != null) {
                cursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting user count: " + e.getMessage());
        } finally {
            db.close();
        }
        return count;
    }
}