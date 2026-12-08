package com.example.sleepqualityapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;import android.content.Context;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.Executors;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

public class PredictionActivity extends AppCompatActivity {

    private static final String MODEL_FILE = "sleep_model.onnx";

    private static final float DEFAULT_HRV = 84.3f;
    private static final float DEFAULT_BODY_TEMPERATURE = 37.3f;
    private static final float DEFAULT_MOVEMENT = 2.5f;
    private static final float DEFAULT_SLEEP_DURATION_HOURS = 6.9f;
    private static final float DEFAULT_CAFFEINE_MG = 200f;
    private static final float DEFAULT_STRESS_LEVEL = 5.4f;
    private static final float DEFAULT_BEDTIME_CONSISTENCY = 0.5f;
    private static final float DEFAULT_LIGHT_EXPOSURE_HOURS = 7.8f;


    private SeekBar seekBarSleepQuality;
    private SeekBar seekBarStress;
    private TextView tvSleepQualityValue;
    private TextView tvStressValue;
    private TextView tvPredictionResult;

    private OrtEnvironment env;
    private OrtSession session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction);

        seekBarSleepQuality = findViewById(R.id.seekBarSleepQuality);
        seekBarStress = findViewById(R.id.seekBarStress);
        tvSleepQualityValue = findViewById(R.id.tvSleepQualityValue);
        tvStressValue = findViewById(R.id.tvStressValue);
        tvPredictionResult = findViewById(R.id.tvPredictionResult);
        Button btnSaveRating = findViewById(R.id.btnSaveRating);
        Button btnPredict = findViewById(R.id.btnPredict);

        seekBarSleepQuality.setOnSeekBarChangeListener(new ValueListener(tvSleepQualityValue));
        seekBarStress.setOnSeekBarChangeListener(new ValueListener(tvStressValue));

        initModel();

        btnSaveRating.setOnClickListener(v -> saveRating());
        btnPredict.setOnClickListener(v -> predict());
    }

    private void initModel() {
        try {
            env = OrtEnvironment.getEnvironment();
            String modelPath = copyAssetToFilesDir(this, MODEL_FILE);
            session = env.createSession(modelPath, new OrtSession.SessionOptions());
        } catch (Exception e) {
            session = null;
            Toast.makeText(this, "Не удалось загрузить модель: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private String copyAssetToFilesDir(Context context, String assetName) throws IOException {
        File outFile = new File(context.getFilesDir(), assetName);
        try (InputStream is = context.getAssets().open(assetName);
             FileOutputStream fos = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                fos.write(buffer, 0, read);
            }
            fos.flush();
        }
        return outFile.getAbsolutePath();
    }


    private void predict() {
        if (session == null) {
            Toast.makeText(this, "Модель не загружена", Toast.LENGTH_LONG).show();
            return;
        }

        AppDatabase db = AppDatabase.getInstance(this);

        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord last = db.sleepRecordDao().getLastRecord();
            if (last == null) {
                runOnUiThread(() -> Toast.makeText(this, "Нет данных для прогноза",
                        Toast.LENGTH_SHORT).show());
                return;
            }

            try {
                float prediction = runInference(buildInput(last));
                String text = String.format(Locale.getDefault(),
                        "Прогноз качества сна: %.1f / 10", prediction);
                runOnUiThread(() -> tvPredictionResult.setText(text));
            }catch (Exception e) {
                String errorMsg = "Ошибка: " + e.getMessage() + "\nПричина: " + e.getCause();
                runOnUiThread(() -> tvPredictionResult.setText(errorMsg));
            }
        });
    }

    private float[] buildInput(SleepRecord r) {
        return new float[]{
                DEFAULT_HRV,
                DEFAULT_BODY_TEMPERATURE,
                DEFAULT_MOVEMENT,
                DEFAULT_SLEEP_DURATION_HOURS,
                DEFAULT_CAFFEINE_MG,
                DEFAULT_STRESS_LEVEL,
                DEFAULT_BEDTIME_CONSISTENCY,
                DEFAULT_LIGHT_EXPOSURE_HOURS
        };
    }

    private float runInference(float[] inputData) throws OrtException {
        String inputName = session.getInputNames().iterator().next();
        try (OnnxTensor tensor = OnnxTensor.createTensor(env, new float[][]{inputData});
             OrtSession.Result result = session.run(java.util.Collections.singletonMap(inputName, tensor))) {
            float[][] output = (float[][]) result.get(0).getValue();
            return output[0][0];
        }
    }

    private void saveRating() {
        int quality = seekBarSleepQuality.getProgress() + 1;
        int stress = seekBarStress.getProgress() + 1;
        AppDatabase db = AppDatabase.getInstance(this);

        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord last = db.sleepRecordDao().getLastRecord();
            if (last == null) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Нет записей. Сначала сохраните место сна",
                        Toast.LENGTH_LONG).show());
                return;
            }
            db.sleepRecordDao().updateUserInput(last.id, quality, stress);
            runOnUiThread(() -> Toast.makeText(this,
                    "Оценка сохранена", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (session != null) {
                session.close();
            }
        } catch (OrtException ignored) {
        }
    }

    private static class ValueListener implements SeekBar.OnSeekBarChangeListener {

        private final TextView target;

        ValueListener(TextView target) {
            this.target = target;
        }

        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            target.setText(String.valueOf(progress + 1));
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }
}