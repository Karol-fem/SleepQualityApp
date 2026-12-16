package com.example.sleepqualityapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private HealthConnectManager healthManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        healthManager = new HealthConnectManager(this);
        healthManager.initialize(this);

        Button btnSleep = findViewById(R.id.btnSleep);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnPrediction = findViewById(R.id.btnPrediction);
        Button btnReadHealth = findViewById(R.id.btnReadHealth);

        btnSleep.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LightSensorActivity.class)));

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnPrediction.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PredictionActivity.class)));

        btnReadHealth.setOnClickListener(v -> {
            healthManager.requestPermissions(MainActivity.this);
            healthManager.readLastNightData(new HealthConnectManager.Callback() {
                @Override
                public void onResult(float sleepHours, int avgHeartRate) {
                    if (sleepHours == 0f && avgHeartRate == 0) {
                        Toast.makeText(MainActivity.this,
                                "Данных за прошлую ночь нет",
                                Toast.LENGTH_LONG).show();
                    } else {
                        String text = String.format("Сон: %.1f ч, пульс: %d уд/мин",
                                sleepHours, avgHeartRate);
                        Toast.makeText(MainActivity.this, text,
                                Toast.LENGTH_LONG).show();
                    }
                }
            });
        });
    }
}