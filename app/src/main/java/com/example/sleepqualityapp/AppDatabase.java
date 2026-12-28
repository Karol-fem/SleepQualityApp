package com.example.sleepqualityapp;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {SleepRecord.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract SleepRecordDao sleepRecordDao();

    private static AppDatabase instance;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN caffeineMg INTEGER NOT NULL DEFAULT 100");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN smokingTime TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN alcoholGrams INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN alcoholTime TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN headacheTime TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN medicationName TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN medicationDose TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN medicationTime TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN customSymptoms TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN lightLux REAL");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN perceptionGap REAL");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN manualSleepStart TEXT");
            database.execSQL("ALTER TABLE sleep_records ADD COLUMN manualSleepEnd TEXT");
        }
    };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "sleep_database"
                    )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}