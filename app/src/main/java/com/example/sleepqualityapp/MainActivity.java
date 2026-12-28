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

        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnReadHealth = findViewById(R.id.btnReadHealth);
        Button btnStartSleep = findViewById(R.id.btnStartSleep);
        Button btnWakeUp = findViewById(R.id.btnWakeUp);
        Button btnStats = findViewById(R.id.btnStats);
        Button btnDayCard = findViewById(R.id.btnDayCard);

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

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

        btnStartSleep.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(this, LightForegroundService.class);
            startForegroundService(serviceIntent);
            Toast.makeText(this, "Запись света запущена", Toast.LENGTH_SHORT).show();
        });

        btnWakeUp.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(this, LightForegroundService.class);
            stopService(serviceIntent);
            Toast.makeText(this, "Запись света остановлена", Toast.LENGTH_SHORT).show();
        });

        btnStats.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, StatsActivity.class)));

        btnDayCard.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DayCardActivity.class)));
    }
}