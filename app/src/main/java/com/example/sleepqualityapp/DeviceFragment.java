package com.example.sleepqualityapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class DeviceFragment extends Fragment {

    private TextView tvDeviceData;
    private CollapsibleListView clvSleep;
    private CollapsibleListView clvGlucose;
    private CollapsibleListView clvExercise;
    private HealthConnectManager healthManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_device, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvDeviceData = view.findViewById(R.id.tvDeviceData);
        clvSleep = view.findViewById(R.id.clvSleep);
        clvGlucose = view.findViewById(R.id.clvGlucose);
        clvExercise = view.findViewById(R.id.clvExercise);

        Button btnAddExercise = view.findViewById(R.id.btnAddExercise);
        btnAddExercise.setOnClickListener(v -> showExerciseDialog());

        healthManager = new HealthConnectManager(requireContext());
        healthManager.initialize((AppCompatActivity) requireActivity());
        healthManager.requestPermissions((AppCompatActivity) requireActivity());

        loadDeviceData();
        readPulseFromHealth();
    }

    private void readPulseFromHealth() {
        healthManager.readLastNightData(new HealthConnectManager.Callback() {
            @Override
            public void onResult(float sleepHours, int avgHeartRate) {
                if (avgHeartRate > 0) {
                    AppDatabase db = AppDatabase.getInstance(requireContext());
                    Executors.newSingleThreadExecutor().execute(() -> {
                        SleepRecord last = db.sleepRecordDao().getLastRecord();
                        if (last == null) {
                            last = new SleepRecord();
                            last.date = now();
                        }
                        last.heartRate = avgHeartRate;
                        if (sleepHours > 0) last.sleepDuration = sleepHours;
                        db.sleepRecordDao().update(last);
                        requireActivity().runOnUiThread(() -> loadDeviceData());
                    });
                }
            }
        });
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
    }

    private String valueOrDash(float v) {
        return v == 0f ? "—" : String.format(Locale.getDefault(), "%.1f", v);
    }

    private String valueOrDash(int v) {
        return v == 0 ? "—" : String.valueOf(v);
    }

    private void showExerciseDialog() {
        EditText etName = new EditText(requireContext());
        etName.setHint("Название тренировки");
        EditText etStart = new EditText(requireContext());
        etStart.setHint("Время начала (HH:MM)");
        EditText etEnd = new EditText(requireContext());
        etEnd.setHint("Время конца (HH:MM)");

        android.widget.LinearLayout ll = new android.widget.LinearLayout(requireContext());
        ll.setOrientation(android.widget.LinearLayout.VERTICAL);
        ll.addView(etName);
        ll.addView(etStart);
        ll.addView(etEnd);

        new AlertDialog.Builder(requireContext())
                .setTitle("Добавить тренировку")
                .setView(ll)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String start = etStart.getText().toString().trim();
                    String end = etEnd.getText().toString().trim();
                    if (name.isEmpty() || start.isEmpty() || end.isEmpty()) {
                        Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String entry = name + " · " + start + "–" + end;
                    clvExercise.addItem(entry);
                    saveExerciseLogs();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void saveExerciseLogs() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord record = db.sleepRecordDao().getLastRecord();
            if (record == null) {
                record = new SleepRecord();
                record.date = now();
            }
            record.exerciseLogs = toJsonArray(clvExercise.getItems());
            db.sleepRecordDao().update(record);
        });
    }

    public void loadDeviceData() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord last = db.sleepRecordDao().getLastRecord();

            String sleep = last == null ? "7.6" : valueOrDash(last.sleepDuration);
            String pulse = last == null ? "64" : valueOrDash(last.heartRate);
            String stress = last == null ? "4" : valueOrDash(last.stressScore);
            String light = last == null ? "2.1" : valueOrDash(last.lightLux);
            String gap = last == null || last.perceptionGap == 0f ? "-1.2"
                    : String.format(Locale.getDefault(), "%.2f", last.perceptionGap);

            StringBuilder sb = new StringBuilder();
            sb.append("Пульс: ").append(pulse).append(" уд/мин\n");
            sb.append("HRV: 42 мс\n");
            sb.append("SpO₂: 97%\n");
            sb.append("Температура: - °C\n");
            sb.append("Движения: -\n");
            sb.append("Стресс с часов: ").append(stress).append("\n");
            sb.append("Храп: -\n");
            sb.append("Свет: ").append(light).append(" лк\n");
            sb.append("Разрыв: ").append(gap).append("\n");

            String deepSleep = last == null ? "—" : valueOrDash(last.deepSleep);
            String remSleep = last == null ? "—" : valueOrDash(last.remSleep);

            List<String> sleepDetails = new ArrayList<>();
            sleepDetails.add("Глубокий сон: " + deepSleep + " ч");
            sleepDetails.add("REM: " + remSleep + " ч");

            String glucose = last == null ? "—" : valueOrDash(last.glucose);
            String glucoseMax = last == null ? "—" : valueOrDash(last.glucoseMax);
            String glucoseMin = last == null ? "—" : valueOrDash(last.glucoseMin);
            String glucoseAvg = last == null ? "—" : valueOrDash(last.glucoseAvg);

            List<String> glucoseDetails = new ArrayList<>();
            glucoseDetails.add("Наибольшее: " + glucoseMax);
            glucoseDetails.add("Наименьшее: " + glucoseMin);
            glucoseDetails.add("Среднее: " + glucoseAvg);

            List<String> exerciseList = new ArrayList<>();
            if (last != null && last.exerciseLogs != null && !last.exerciseLogs.isEmpty()) {
                try {
                    JSONArray arr = new JSONArray(last.exerciseLogs);
                    for (int i = 0; i < arr.length(); i++) {
                        exerciseList.add(arr.getString(i));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            requireActivity().runOnUiThread(() -> {
                tvDeviceData.setText(sb.toString());
                clvSleep.setTitle("Сон: " + sleep + " ч");
                clvSleep.setItems(sleepDetails);
                clvGlucose.setTitle("Глюкоза: " + glucose);
                clvGlucose.setItems(glucoseDetails);
                clvExercise.setTitle("Тренировки");
                clvExercise.setItems(exerciseList);
            });
        });
    }

    private String toJsonArray(List<String> list) {
        JSONArray arr = new JSONArray();
        for (String s : list) arr.put(s);
        return arr.toString();
    }
}