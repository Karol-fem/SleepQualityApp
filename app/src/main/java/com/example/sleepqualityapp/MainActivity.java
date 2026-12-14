package com.example.sleepqualityapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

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

        btnSleep.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LightSensorActivity.class)));

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnPrediction.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PredictionActivity.class)));

        healthManager.requestPermissions(this);
    }
}