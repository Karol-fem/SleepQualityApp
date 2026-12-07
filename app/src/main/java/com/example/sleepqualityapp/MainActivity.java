package com.example.sleepqualityapp;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnSleep = findViewById(R.id.btnSleep);

        btnSleep.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LightSensorActivity.class);
            startActivity(intent);
        });
    }
}