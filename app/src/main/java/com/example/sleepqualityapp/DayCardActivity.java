package com.example.sleepqualityapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class DayCardActivity extends AppCompatActivity {

    private SeekBar seekBarStress;
    private TextView tvStressValue;
    private EditText etStressLabel;
    private Spinner spinnerStressLogs;
    private Spinner spinnerMedicationLogs;
    private Spinner spinnerSymptomLogs;
    private Spinner spinnerSmokingLogs;
    private Spinner spinnerAlcoholLogs;
    private TextView tvDeviceData;
    private Button btnHeadache;

    private List<String> stressLogs = new ArrayList<>();
    private List<String> medicationLogs = new ArrayList<>();
    private List<String> symptomLogs = new ArrayList<>();
    private List<String> smokingLogs = new ArrayList<>();
    private List<String> alcoholLogs = new ArrayList<>();
    private HealthConnectManager healthManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_day_card);

        healthManager = new HealthConnectManager(this);
        healthManager.initialize(this);
        healthManager.requestPermissions(this);
        seekBarStress = findViewById(R.id.seekBarStress);
        tvStressValue = findViewById(R.id.tvStressValue);
        etStressLabel = findViewById(R.id.etStressLabel);
        spinnerStressLogs = findViewById(R.id.spinnerStressLogs);
        spinnerMedicationLogs = findViewById(R.id.spinnerMedicationLogs);
        spinnerSymptomLogs = findViewById(R.id.spinnerSymptomLogs);
        spinnerSmokingLogs = findViewById(R.id.spinnerSmokingLogs);
        spinnerAlcoholLogs = findViewById(R.id.spinnerAlcoholLogs);
        tvDeviceData = findViewById(R.id.tvDeviceData);
        btnHeadache = findViewById(R.id.btnHeadache);

        Button btnAddStress = findViewById(R.id.btnAddStress);
        Button btnAddMedication = findViewById(R.id.btnAddMedication);
        Button btnAddSymptom = findViewById(R.id.btnAddSymptom);
        Button btnAddSmoking = findViewById(R.id.btnAddSmoking);
        Button btnAddAlcohol = findViewById(R.id.btnAddAlcohol);
        Button btnSaveDay = findViewById(R.id.btnSaveDay);



        seekBarStress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvStressValue.setText(String.valueOf(progress + 1));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnAddStress.setOnClickListener(v -> addStress());
        btnAddMedication.setOnClickListener(v -> showMedicationDialog());
        btnHeadache.setOnClickListener(v -> {
            btnHeadache.setText("Отмечена боль в голове");
            btnHeadache.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF555555));
            saveHeadacheTime();
        });
        btnAddSymptom.setOnClickListener(v -> showSymptomDialog());
        btnAddSmoking.setOnClickListener(v -> addSmoking());
        btnAddAlcohol.setOnClickListener(v -> showAlcoholDialog());
        btnSaveDay.setOnClickListener(v -> saveDay());

        loadDeviceData();
        readPulseFromHealth();
    }

    private void readPulseFromHealth() {
        healthManager.readLastNightData(new HealthConnectManager.Callback() {
            @Override
            public void onResult(float sleepHours, int avgHeartRate) {
                if (avgHeartRate > 0) {
                    AppDatabase db = AppDatabase.getInstance(DayCardActivity.this);
                    Executors.newSingleThreadExecutor().execute(() -> {
                        SleepRecord last = db.sleepRecordDao().getLastRecord();
                        if (last == null) {
                            last = new SleepRecord();
                            last.date = now();
                        }
                        last.heartRate = avgHeartRate;
                        if (sleepHours > 0) last.sleepDuration = sleepHours;
                        db.sleepRecordDao().update(last);
                        runOnUiThread(() -> loadDeviceData());
                    });
                }
            }
        });
    }
    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
    }

    private void refreshSpinner(Spinner spinner, List<String> data) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, data);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void addStress() {
        int stress = seekBarStress.getProgress() + 1;
        String label = etStressLabel.getText().toString().trim();
        String entry = stress + " — " + (label.isEmpty() ? "без описания" : label) + " · " + now();
        stressLogs.add(entry);
        refreshSpinner(spinnerStressLogs, stressLogs);
        etStressLabel.setText("");
    }

    private void showMedicationDialog() {
        EditText etName = new EditText(this);
        etName.setHint("Название препарата");
        EditText etDose = new EditText(this);
        etDose.setHint("Доза");
        EditText etTime = new EditText(this);
        etTime.setHint("Время приёма");
        etTime.setText(now());

        android.widget.LinearLayout ll = new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL);
        ll.addView(etName);
        ll.addView(etDose);
        ll.addView(etTime);

        new AlertDialog.Builder(this)
                .setTitle("Добавить препарат")
                .setView(ll)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Название обязательно", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String dose = etDose.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    medicationLogs.add(name + " " + dose + " · " + time);
                    refreshSpinner(spinnerMedicationLogs, medicationLogs);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void saveHeadacheTime() {
        AppDatabase db = AppDatabase.getInstance(this);
        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord last = db.sleepRecordDao().getLastRecord();
            if (last == null) {
                last = new SleepRecord();
                last.date = now();
            }
            last.headacheTime = now();
            db.sleepRecordDao().update(last);
        });
    }

    private void showSymptomDialog() {
        EditText et = new EditText(this);
        et.setHint("Название симптома");
        new AlertDialog.Builder(this)
                .setTitle("Добавить симптом")
                .setView(et)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String s = et.getText().toString().trim();
                    if (!s.isEmpty()) {
                        symptomLogs.add(s);
                        refreshSpinner(spinnerSymptomLogs, symptomLogs);
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void addSmoking() {
        smokingLogs.add("Курение · " + now());
        refreshSpinner(spinnerSmokingLogs, smokingLogs);
    }

    private void showAlcoholDialog() {
        EditText etGrams = new EditText(this);
        etGrams.setHint("Алкоголь, г");
        etGrams.setText("20");
        EditText etTime = new EditText(this);
        etTime.setHint("Время");
        etTime.setText(now());

        android.widget.LinearLayout ll = new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL);
        ll.addView(etGrams);
        ll.addView(etTime);

        new AlertDialog.Builder(this)
                .setTitle("Добавить алкоголь")
                .setView(ll)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String grams = etGrams.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    alcoholLogs.add(grams + " г · " + time);
                    refreshSpinner(spinnerAlcoholLogs, alcoholLogs);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void saveDay() {
        int stress = seekBarStress.getProgress() + 1;
        AppDatabase db = AppDatabase.getInstance(this);
        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord record = db.sleepRecordDao().getLastRecord();
            if (record == null) {
                record = new SleepRecord();
                record.date = now();
            }
            record.subjectiveStress = stress;
            record.stressLogs = toJsonArray(stressLogs);
            record.medicationLogs = toJsonArray(medicationLogs);
            record.symptomLogs = toJsonArray(symptomLogs);
            record.smokingLogs = toJsonArray(smokingLogs);
            record.alcoholLogs = toJsonArray(alcoholLogs);
            db.sleepRecordDao().update(record);
            runOnUiThread(() -> Toast.makeText(this, "День сохранён", Toast.LENGTH_SHORT).show());
        });
    }

    private String toJsonArray(List<String> list) {
        JSONArray arr = new JSONArray();
        for (String s : list) arr.put(s);
        return arr.toString();
    }

    private String valueOrDash(float v) {
        return v == 0f ? "—" : String.format(Locale.getDefault(), "%.1f", v);
    }

    private String valueOrDash(int v) {
        return v == 0 ? "—" : String.valueOf(v);
    }

    private void loadDeviceData() {
        AppDatabase db = AppDatabase.getInstance(this);
        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord last = db.sleepRecordDao().getLastRecord();

            String sleep = last == null ? "7.6" : valueOrDash(last.sleepDuration);
            String pulse = last == null ? "64" : valueOrDash(last.heartRate);
            String stress = last == null ? "4" : valueOrDash(last.stressScore);
            String light = last == null ? "2.1" : valueOrDash(last.lightLux);
            String gap = last == null || last.perceptionGap == 0f ? "-1.2"
                    : String.format(Locale.getDefault(), "%.2f", last.perceptionGap);

            StringBuilder sb = new StringBuilder();
            sb.append("Сон: ").append(sleep).append(" ч\n");
            sb.append("Пульс: ").append(pulse).append(" уд/мин\n");
            sb.append("HRV: 42 мс\n");
            sb.append("SpO₂: 97%\n");
            sb.append("Температура: - °C\n");
            sb.append("Движения: -\n");
            sb.append("Стресс с часов: ").append(stress).append("\n");
            sb.append("Храп: -\n");
            sb.append("Свет: ").append(light).append(" лк\n");
            sb.append("Разрыв: ").append(gap).append("\n");

            runOnUiThread(() -> tvDeviceData.setText(sb.toString()));
        });
    }
}