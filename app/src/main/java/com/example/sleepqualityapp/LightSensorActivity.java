package com.example.sleepqualityapp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class LightSensorActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor lightSensor;
    private TextView tvLuxValue;
    private TextView tvLightCategory;
    private float currentLux = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_light_sensor);

        tvLuxValue = findViewById(R.id.tvLuxValue);
        tvLightCategory = findViewById(R.id.tvLightCategory);
        Button btnSaveLocation = findViewById(R.id.btnSaveLocation);
        Button btnBack = findViewById(R.id.btnBack);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

        if (lightSensor == null) {
            Toast.makeText(this, "Датчик освещенности не найден", Toast.LENGTH_LONG).show();
            btnSaveLocation.setEnabled(false);
        }

        btnSaveLocation.setOnClickListener(v -> {
            String message = String.format(Locale.getDefault(), "Место сохранено! %.1f lx", currentLux);
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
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

    private String getLightCategory(float lux)
    {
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