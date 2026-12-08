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
    private SeekBar seekBarStress;
    private TextView tvSleepQualityValue;
    private TextView tvStressValue;
    private TextView tvPredictionResult;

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

        seekBarSleepQuality.setOnSeekBarChangeListener(
                new ValueListener(tvSleepQualityValue));
        seekBarStress.setOnSeekBarChangeListener(
                new ValueListener(tvStressValue));

        btnSaveRating.setOnClickListener(v -> saveRating());

        btnPredict.setOnClickListener(v ->
                tvPredictionResult.setText("Прогноз будет здесь"));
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