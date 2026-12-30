package com.example.sleepqualityapp;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "sleep_records")
public class SleepRecord {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public float prediction;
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

    public int caffeineMg = 100;
    public String smokingTime;
    public int alcoholGrams = 0;
    public String alcoholTime;
    public String headacheTime;
    public String medicationName;
    public String medicationDose;
    public String medicationTime;
    public String customSymptoms;
    public Float lightLux;
    public Float perceptionGap;
    public String manualSleepStart;
    public String manualSleepEnd;
    public String stressLogs;
    public String medicationLogs;
    public String smokingLogs;
    public String alcoholLogs;
    public String symptomLogs;
    public float deepSleep;
    public float remSleep;
    public float glucose;
    public float glucoseMax;
    public float glucoseMin;
    public float glucoseAvg;
    public String exerciseLogs;
    public int carbs;
    public int fats;
    public int fiber;
    public String cyclePhase;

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

    public int getCaffeineMg() {
        return caffeineMg;
    }

    public void setCaffeineMg(int caffeineMg) {
        this.caffeineMg = caffeineMg;
    }

    public String getSmokingTime() {
        return smokingTime;
    }

    public void setSmokingTime(String smokingTime) {
        this.smokingTime = smokingTime;
    }

    public int getAlcoholGrams() {
        return alcoholGrams;
    }

    public void setAlcoholGrams(int alcoholGrams) {
        this.alcoholGrams = alcoholGrams;
    }

    public String getAlcoholTime() {
        return alcoholTime;
    }

    public void setAlcoholTime(String alcoholTime) {
        this.alcoholTime = alcoholTime;
    }

    public String getHeadacheTime() {
        return headacheTime;
    }

    public void setHeadacheTime(String headacheTime) {
        this.headacheTime = headacheTime;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        this.medicationName = medicationName;
    }

    public String getMedicationDose() {
        return medicationDose;
    }

    public void setMedicationDose(String medicationDose) {
        this.medicationDose = medicationDose;
    }

    public String getMedicationTime() {
        return medicationTime;
    }

    public void setMedicationTime(String medicationTime) {
        this.medicationTime = medicationTime;
    }

    public String getCustomSymptoms() {
        return customSymptoms;
    }

    public void setCustomSymptoms(String customSymptoms) {
        this.customSymptoms = customSymptoms;
    }

    public Float getLightLux() {
        return lightLux;
    }

    public void setLightLux(Float lightLux) {
        this.lightLux = lightLux;
    }

    public Float getPerceptionGap() {
        return perceptionGap;
    }

    public void setPerceptionGap(Float perceptionGap) {
        this.perceptionGap = perceptionGap;
    }

    public String getManualSleepStart() {
        return manualSleepStart;
    }

    public void setManualSleepStart(String manualSleepStart) {
        this.manualSleepStart = manualSleepStart;
    }

    public String getManualSleepEnd() {
        return manualSleepEnd;
    }

    public void setManualSleepEnd(String manualSleepEnd) {
        this.manualSleepEnd = manualSleepEnd;
    }
}