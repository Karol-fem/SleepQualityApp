package com.example.sleepqualityapp;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "sleep_records")
public class SleepRecord {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String date;
    public float luxValue;
    public String lightCategory;
    public int sleepQuality;
    public int heartRate;
    public float sleepDuration;
    public int stressScore;
    public int subjectiveStress;
    public String timezone;
    public float daylightHours;

    public SleepRecord() {
    }

    @Ignore
    public SleepRecord(String date, float luxValue, String lightCategory, int sleepQuality,
                       int heartRate, float sleepDuration, int stressScore,
                       int subjectiveStress, String timezone, float daylightHours) {
        this.date = date;
        this.luxValue = luxValue;
        this.lightCategory = lightCategory;
        this.sleepQuality = sleepQuality;
        this.heartRate = heartRate;
        this.sleepDuration = sleepDuration;
        this.stressScore = stressScore;
        this.subjectiveStress = subjectiveStress;
        this.timezone = timezone;
        this.daylightHours = daylightHours;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public float getLuxValue() {
        return luxValue;
    }

    public void setLuxValue(float luxValue) {
        this.luxValue = luxValue;
    }

    public String getLightCategory() {
        return lightCategory;
    }

    public void setLightCategory(String lightCategory) {
        this.lightCategory = lightCategory;
    }

    public int getSleepQuality() {
        return sleepQuality;
    }

    public void setSleepQuality(int sleepQuality) {
        this.sleepQuality = sleepQuality;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public float getSleepDuration() {
        return sleepDuration;
    }

    public void setSleepDuration(float sleepDuration) {
        this.sleepDuration = sleepDuration;
    }

    public int getStressScore() {
        return stressScore;
    }

    public void setStressScore(int stressScore) {
        this.stressScore = stressScore;
    }

    public int getSubjectiveStress() {
        return subjectiveStress;
    }

    public void setSubjectiveStress(int subjectiveStress) {
        this.subjectiveStress = subjectiveStress;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public float getDaylightHours() {
        return daylightHours;
    }

    public void setDaylightHours(float daylightHours) {
        this.daylightHours = daylightHours;
    }
}