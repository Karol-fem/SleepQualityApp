package com.example.sleepqualityapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SleepRecordDao {

    @Insert
    long insert(SleepRecord record);

    @Query("SELECT * FROM sleep_records ORDER BY id DESC")
    List<SleepRecord> getAllRecords();

    @Query("UPDATE sleep_records SET sleepQuality = :quality, subjectiveStress = :stress WHERE id = :id")
    void updateUserInput(int id, int quality, int stress);

    @Query("SELECT * FROM sleep_records ORDER BY id DESC LIMIT 1")
    SleepRecord getLastRecord();
}