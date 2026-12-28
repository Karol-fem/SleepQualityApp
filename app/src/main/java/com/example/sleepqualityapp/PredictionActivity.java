package com.example.sleepqualityapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.Executors;

public class PredictionActivity extends AppCompatActivity {

    private SeekBar seekBarSleepQuality;
    private TextView tvSleepQualityValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction);

        seekBarSleepQuality = findViewById(R.id.seekBarSleepQuality);
        tvSleepQualityValue = findViewById(R.id.tvSleepQualityValue);
        Button btnSaveRating = findViewById(R.id.btnSaveRating);

        seekBarSleepQuality.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvSleepQualityValue.setText(String.valueOf(progress + 1));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnSaveRating.setOnClickListener(v -> saveRating());
    }

    private void saveRating() {
        int quality = seekBarSleepQuality.getProgress() + 1;
        AppDatabase db = AppDatabase.getInstance(this);

        Executors.newSingleThreadExecutor().execute(() -> {
            SleepRecord last = db.sleepRecordDao().getLastRecord();
            if (last == null) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Нет записей. Сначала сохраните замер света",
                        Toast.LENGTH_LONG).show());
                return;
            }

            db.sleepRecordDao().updateUserInput(last.id, quality, last.subjectiveStress);

            if (last.prediction != 0f) {
                float gap = quality - last.prediction; // оценка − прогноз
                db.sleepRecordDao().updatePerceptionGap(last.id, gap);
            }

            runOnUiThread(() -> Toast.makeText(this,
                    "Оценка сохранена", Toast.LENGTH_SHORT).show());
        });
    }
}