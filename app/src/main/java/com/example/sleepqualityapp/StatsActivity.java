package com.example.sleepqualityapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import java.util.concurrent.Executors;

public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        TextView tvStats = findViewById(R.id.tvStats);
        AppDatabase db = AppDatabase.getInstance(this);

        Executors.newSingleThreadExecutor().execute(() -> {
            float gap7 = db.sleepRecordDao().getAvgPerceptionGap7();
            float gap30 = db.sleepRecordDao().getAvgPerceptionGap30();
            float sleep7 = db.sleepRecordDao().getAvgSleepDuration7();
            float stress7 = db.sleepRecordDao().getAvgStress7();
            float caffeine7 = db.sleepRecordDao().getAvgCaffeine7();
            float light7 = db.sleepRecordDao().getAvgLight7();
            float alcohol7 = db.sleepRecordDao().getAvgAlcohol7();
            int smoking7 = db.sleepRecordDao().getSmokingCount7();

            String text = String.format(Locale.getDefault(),
                    "Разрыв восприятия (неделя): %.2f\n" +
                            "Разрыв восприятия (месяц): %.2f\n" +
                            "Средний сон: %.1f ч\n" +
                            "Средний стресс: %.1f\n" +
                            "Средний кофеин: %.0f мг\n" +
                            "Средний свет: %.1f лк\n" +
                            "Алкоголь (среднее): %.0f г\n" +
                            "Курение (отметок): %d\n",
                    gap7, gap30, sleep7, stress7, caffeine7, light7, alcohol7, smoking7);

            if (gap7 < -1.5f) {
                text += "\n⚠ Разрыв стабильно отрицательный — повод обратиться к врачу.";;
            }

            String finalText = text;
            runOnUiThread(() -> tvStats.setText(finalText));
        });
    }
}