package com.example.sleepqualityapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SleepRecordDao {

    @Insert
    long insert(SleepRecord record);

    @Update
    void update(SleepRecord record);

    @Query("SELECT * FROM sleep_records ORDER BY id DESC")
    List<SleepRecord> getAllRecords();

    @Query("SELECT * FROM sleep_records WHERE id = :id")
    SleepRecord getRecordById(int id);

    @Query("UPDATE sleep_records SET sleepQuality = :quality, subjectiveStress = :stress WHERE id = :id")
    void updateUserInput(int id, int quality, int stress);

    @Query("SELECT * FROM sleep_records ORDER BY id DESC LIMIT 1")
    SleepRecord getLastRecord();

    @Query("UPDATE sleep_records SET lightLux = :lux WHERE id = :id")
    void updateLightLux(int id, float lux);

    @Query("UPDATE sleep_records SET perceptionGap = :gap WHERE id = :id")
    void updatePerceptionGap(int id, float gap);

    @Query("SELECT AVG(perceptionGap) FROM sleep_records WHERE id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 7)")
    float getAvgPerceptionGap7();

    @Query("SELECT AVG(perceptionGap) FROM sleep_records WHERE id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 30)")
    float getAvgPerceptionGap30();

    @Query("SELECT AVG(sleepDuration) FROM sleep_records WHERE id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 7)")
    float getAvgSleepDuration7();

    @Query("SELECT AVG(subjectiveStress) FROM sleep_records WHERE id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 7)")
    float getAvgStress7();

    @Query("SELECT AVG(caffeineMg) FROM sleep_records WHERE id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 7)")
    float getAvgCaffeine7();

    @Query("SELECT AVG(lightLux) FROM sleep_records WHERE id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 7)")
    float getAvgLight7();

    @Query("SELECT AVG(alcoholGrams) FROM sleep_records WHERE id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 7)")
    float getAvgAlcohol7();

    @Query("SELECT COUNT(*) FROM sleep_records WHERE smokingTime IS NOT NULL AND id IN (SELECT id FROM sleep_records ORDER BY id DESC LIMIT 7)")
    int getSmokingCount7();
}