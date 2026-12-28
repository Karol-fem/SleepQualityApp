package com.example.sleepqualityapp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

public class LightSensorActivity extends AppCompatActivity implements SensorEventListener {

    private static final String MODEL_NAME = "sleep_model.onnx";

    private SensorManager sensorManager;
    private Sensor lightSensor;
    private TextView tvLuxValue;
    private TextView tvLightCategory;
    private TextView tvStressValue;
    private TextView tvPredictionResult;
    private SeekBar seekBarStress;
    private float currentLux = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_light_sensor);

        tvLuxValue = findViewById(R.id.tvLuxValue);
        tvLightCategory = findViewById(R.id.tvLightCategory);
        tvStressValue = findViewById(R.id.tvStressValue);
        tvPredictionResult = findViewById(R.id.tvPredictionResult);
        seekBarStress = findViewById(R.id.seekBarStress);
        Button btnSaveLocation = findViewById(R.id.btnSaveLocation);
        Button btnGetPrediction = findViewById(R.id.btnGetPrediction);
        Button btnBack = findViewById(R.id.btnBack);

        seekBarStress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvStressValue.setText("Стресс: " + (progress + 1) + " / 10");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

        if (lightSensor == null) {
            Toast.makeText(this, "Датчик освещенности не найден", Toast.LENGTH_LONG).show();
            btnSaveLocation.setEnabled(false);
            btnGetPrediction.setEnabled(false);
        }

        btnSaveLocation.setOnClickListener(v -> {
            SleepRecord record = new SleepRecord();
            record.date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
            record.luxValue = currentLux;
            record.lightCategory = getLightCategory(currentLux);
            record.subjectiveStress = seekBarStress.getProgress() + 1;

            AppDatabase db = AppDatabase.getInstance(this);
            Context appContext = getApplicationContext();

            Executors.newSingleThreadExecutor().execute(() -> {
                db.sleepRecordDao().insert(record);
                runOnUiThread(() ->
                        Toast.makeText(appContext, "Запись сохранена!", Toast.LENGTH_SHORT).show());
            });
        });

        btnGetPrediction.setOnClickListener(v -> {
            final float lux = currentLux;
            final int stress = seekBarStress.getProgress() + 1;

            SleepRecord record = new SleepRecord();
            record.date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
            record.luxValue = lux;
            record.lightCategory = getLightCategory(lux);
            record.subjectiveStress = stress;

            AppDatabase db = AppDatabase.getInstance(this);

            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    db.sleepRecordDao().insert(record);

                    double sleepDuration = 8.0;
                    double heartRate = 70.0;
                    try {
                        List<SleepRecord> all = db.sleepRecordDao().getAllRecords();
                        if (all != null && !all.isEmpty()) {
                            int from = Math.max(0, all.size() - 7);
                            double durSum = 0;
                            int durCount = 0;
                            double hrSum = 0;
                            int hrCount = 0;
                            for (int i = from; i < all.size(); i++) {
                                SleepRecord r = all.get(i);
                                if (r.sleepDuration > 0) {
                                    durSum += r.sleepDuration;
                                    durCount++;
                                }
                                if (r.heartRate > 0) {
                                    hrSum += r.heartRate;
                                    hrCount++;
                                }
                            }
                            if (durCount > 0) sleepDuration = durSum / durCount;
                            if (hrCount > 0) heartRate = hrSum / hrCount;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    final float prediction = predictWithModel(lux, stress, sleepDuration, heartRate);
                    record.prediction = prediction;
                    db.sleepRecordDao().update(record);

                    runOnUiThread(() -> {
                        String text = String.format(Locale.getDefault(),
                                "Прогноз на текущую ночь: %.1f / 10", prediction);
                        tvPredictionResult.setText(text);
                        Toast.makeText(LightSensorActivity.this, text, Toast.LENGTH_LONG).show();
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() ->
                            Toast.makeText(LightSensorActivity.this,
                                    "Ошибка сохранения/прогноза", Toast.LENGTH_SHORT).show());
                }
            });
        });

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) {
            return;
        }

        currentLux = event.values[0];
        tvLuxValue.setText(String.format(Locale.getDefault(), "%.1f lx", currentLux));
        tvLightCategory.setText(getLightCategory(currentLux));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private float predictWithModel(float lux, int stress, double sleepDuration, double heartRate) {
        float result = 0f;
        OrtEnvironment env = null;
        OrtSession session = null;
        OnnxTensor tensor = null;
        OrtSession.Result output = null;
        try {
            env = OrtEnvironment.getEnvironment();
            InputStream is = getAssets().open(MODEL_NAME);
            byte[] modelBytes = readAllBytes(is);
            is.close();
            session = env.createSession(modelBytes);

            String inputName = session.getInputNames().iterator().next();

            float[] features = new float[]{
                    lux,
                    stress,
                    (float) sleepDuration,
                    (float) heartRate,
                    0f,
                    0f,
                    5f,
                    0f
            };

            long[] shape = new long[]{1, features.length};
            tensor = OnnxTensor.createTensor(env, java.nio.FloatBuffer.wrap(features), shape);

            Map<String, OnnxTensor> inputs = new HashMap<>();
            inputs.put(inputName, tensor);

            output = session.run(inputs);
            Object value = output.get(0).getValue();

            if (value instanceof float[][]) {
                result = ((float[][]) value)[0][0];
            } else if (value instanceof float[]) {
                result = ((float[]) value)[0];
            } else if (value instanceof double[][]) {
                result = (float) ((double[][]) value)[0][0];
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (tensor != null) tensor.close();
                if (output != null) output.close();
                if (session != null) session.close();
                if (env != null) env.close();
            } catch (Exception ignored) {
            }
        }

        if (result < 0f) result = 0f;
        if (result > 10f) result = 10f;
        return result;
    }

    private byte[] readAllBytes(InputStream is) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = is.read(chunk)) != -1) {
            buffer.write(chunk, 0, read);
        }
        return buffer.toByteArray();
    }

    private String getLightCategory(float lux) {
        if (lux <= 0.1f) {
            return "Темнота";
        } else if (lux <= 5.0f) {
            return "Очень слабый свет";
        } else if (lux <= 30.0f) {
            return "Слабый свет";
        } else if (lux <= 100.0f) {
            return "Умеренный свет";
        } else {
            return "Яркий свет";
        }
    }
}