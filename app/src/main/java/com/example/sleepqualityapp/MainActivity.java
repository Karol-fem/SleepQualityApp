package com.example.sleepqualityapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity
{

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnSleep = findViewById(R.id.btnSleep);
        Button btnHistory = findViewById(R.id.btnHistory);

        btnSleep.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LightSensorActivity.class)));

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        Button btnPrediction = findViewById(R.id.btnPrediction);
        btnPrediction.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PredictionActivity.class)));
    }
}