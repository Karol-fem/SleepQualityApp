package com.example.sleepqualityapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class SubjectiveFragment extends Fragment {

    private SeekBar seekBarStress;
    private TextView tvStressValue;
    private EditText etStressLabel;
    private Button btnHeadache;

    private CollapsibleListView clvStressLogs;
    private CollapsibleListView clvCaffeineLogs;
    private CollapsibleListView clvMedicationLogs;
    private CollapsibleListView clvSymptomLogs;
    private CollapsibleListView clvSmokingLogs;
    private CollapsibleListView clvAlcoholLogs;

    private EditText etCarbs;
    private EditText etFats;
    private EditText etFiber;
    private Spinner spinnerCyclePhase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_subjective, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        seekBarStress = view.findViewById(R.id.seekBarStress);
        tvStressValue = view.findViewById(R.id.tvStressValue);
        etStressLabel = view.findViewById(R.id.etStressLabel);
        btnHeadache = view.findViewById(R.id.btnHeadache);

        clvStressLogs = view.findViewById(R.id.clvStressLogs);
        clvCaffeineLogs = view.findViewById(R.id.clvCaffeineLogs);
        clvMedicationLogs = view.findViewById(R.id.clvMedicationLogs);
        clvSymptomLogs = view.findViewById(R.id.clvSymptomLogs);
        clvSmokingLogs = view.findViewById(R.id.clvSmokingLogs);
        clvAlcoholLogs = view.findViewById(R.id.clvAlcoholLogs);

        clvStressLogs.setTitle("Стресс");
        clvCaffeineLogs.setTitle("Кофеин");
        clvMedicationLogs.setTitle("Препараты");
        clvSymptomLogs.setTitle("Симптомы");
        clvSmokingLogs.setTitle("Курение");
        clvAlcoholLogs.setTitle("Алкоголь");

        etCarbs = view.findViewById(R.id.etCarbs);
        etFats = view.findViewById(R.id.etFats);
        etFiber = view.findViewById(R.id.etFiber);
        spinnerCyclePhase = view.findViewById(R.id.spinnerCyclePhase);

        String[] phases = {"—", "Фолликулярная", "Овуляция", "Лютеиновая", "Менструация"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, phases);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCyclePhase.setAdapter(adapter);

        Button btnEditCyclePhase = view.findViewById(R.id.btnEditCyclePhase);
        btnEditCyclePhase.setOnClickListener(v -> {
            spinnerCyclePhase.performClick();
        });

        Button btnAddStress = view.findViewById(R.id.btnAddStress);
        Button btnAddMedication = view.findViewById(R.id.btnAddMedication);
        Button btnAddSymptom = view.findViewById(R.id.btnAddSymptom);
        Button btnAddSmoking = view.findViewById(R.id.btnAddSmoking);
        Button btnAddAlcohol = view.findViewById(R.id.btnAddAlcohol);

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

        loadDataFromDatabase();
    }

    private void loadDataFromDatabase() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord last = db.sleepRecordDao().getLastRecord();
            if (last != null) {
                requireActivity().runOnUiThread(() -> {
                    if (last.carbs > 0) etCarbs.setText(String.valueOf(last.carbs));
                    if (last.fats > 0) etFats.setText(String.valueOf(last.fats));
                    if (last.fiber > 0) etFiber.setText(String.valueOf(last.fiber));
                    if (last.cyclePhase != null && !last.cyclePhase.isEmpty()) {
                        String[] phases = {"—", "Фолликулярная", "Овуляция", "Лютеиновая", "Менструация"};
                        for (int i = 0; i < phases.length; i++) {
                            if (phases[i].equals(last.cyclePhase)) {
                                spinnerCyclePhase.setSelection(i);
                                break;
                            }
                        }
                    }
                });
            }
        });
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
    }

    private void addStress() {
        int stress = seekBarStress.getProgress() + 1;
        String label = etStressLabel.getText().toString().trim();
        String entry = stress + " — " + (label.isEmpty() ? "без описания" : label) + " · " + now();
        clvStressLogs.addItem(entry);
        etStressLabel.setText("");
    }

    private void showMedicationDialog() {
        EditText etName = new EditText(requireContext());
        etName.setHint("Название препарата");
        EditText etDose = new EditText(requireContext());
        etDose.setHint("Доза");
        EditText etTime = new EditText(requireContext());
        etTime.setHint("Время приёма");
        etTime.setText(now());

        android.widget.LinearLayout ll = new android.widget.LinearLayout(requireContext());
        ll.setOrientation(android.widget.LinearLayout.VERTICAL);
        ll.addView(etName);
        ll.addView(etDose);
        ll.addView(etTime);

        new AlertDialog.Builder(requireContext())
                .setTitle("Добавить препарат")
                .setView(ll)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Название обязательно", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String dose = etDose.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    clvMedicationLogs.addItem(name + " " + dose + " · " + time);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void saveHeadacheTime() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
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
        EditText et = new EditText(requireContext());
        et.setHint("Название симптома");
        new AlertDialog.Builder(requireContext())
                .setTitle("Добавить симптом")
                .setView(et)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String s = et.getText().toString().trim();
                    if (!s.isEmpty()) {
                        clvSymptomLogs.addItem(s);
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void addSmoking() {
        clvSmokingLogs.addItem("Курение · " + now());
    }

    private void showAlcoholDialog() {
        EditText etGrams = new EditText(requireContext());
        etGrams.setHint("Алкоголь, г");
        etGrams.setText("20");
        EditText etTime = new EditText(requireContext());
        etTime.setHint("Время");
        etTime.setText(now());

        android.widget.LinearLayout ll = new android.widget.LinearLayout(requireContext());
        ll.setOrientation(android.widget.LinearLayout.VERTICAL);
        ll.addView(etGrams);
        ll.addView(etTime);

        new AlertDialog.Builder(requireContext())
                .setTitle("Добавить алкоголь")
                .setView(ll)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String grams = etGrams.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    clvAlcoholLogs.addItem(grams + " г · " + time);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    public void saveDay() {
        int stress = seekBarStress.getProgress() + 1;
        final int carbs = parseOrZero(etCarbs);
        final int fats = parseOrZero(etFats);
        final int fiber = parseOrZero(etFiber);
        final String cyclePhase = spinnerCyclePhase.getSelectedItem().toString();

        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord record = db.sleepRecordDao().getLastRecord();
            if (record == null) {
                record = new SleepRecord();
                record.date = now();
            }
            record.subjectiveStress = stress;
            record.stressLogs = toJsonArray(clvStressLogs.getItems());
            record.medicationLogs = toJsonArray(clvMedicationLogs.getItems());
            record.symptomLogs = toJsonArray(clvSymptomLogs.getItems());
            record.smokingLogs = toJsonArray(clvSmokingLogs.getItems());
            record.alcoholLogs = toJsonArray(clvAlcoholLogs.getItems());
            record.carbs = carbs;
            record.fats = fats;
            record.fiber = fiber;
            record.cyclePhase = cyclePhase;
            db.sleepRecordDao().update(record);
            requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(), "День сохранён", Toast.LENGTH_SHORT).show());
        });
    }

    private int parseOrZero(EditText et) {
        String text = et.getText().toString().trim();
        if (text.isEmpty()) return 0;
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String toJsonArray(List<String> list) {
        JSONArray arr = new JSONArray();
        for (String s : list) arr.put(s);
        return arr.toString();
    }
}