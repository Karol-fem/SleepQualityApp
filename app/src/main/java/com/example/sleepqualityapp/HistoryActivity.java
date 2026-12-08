package com.example.sleepqualityapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rvHistory = findViewById(R.id.rvHistory);
        Button btnBack = findViewById(R.id.btnBackHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        btnBack.setOnClickListener(v -> finish());

        AppDatabase db = AppDatabase.getInstance(this);
        Executors.newSingleThreadExecutor().execute(() -> {
            List<SleepRecord> records = db.sleepRecordDao().getAllRecords();
            runOnUiThread(() -> rvHistory.setAdapter(new HistoryAdapter(records)));
        });
    }

    private static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

        private final List<SleepRecord> items;

        HistoryAdapter(List<SleepRecord> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_history, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            SleepRecord record = items.get(position);
            holder.tvDate.setText(record.date);
            holder.tvCategory.setText(record.lightCategory);

            if (record.sleepQuality > 0) {
                holder.tvQuality.setText("Оценка сна: " + record.sleepQuality);
                holder.tvQuality.setVisibility(View.VISIBLE);
            } else {
                holder.tvQuality.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvDate;
            final TextView tvCategory;
            final TextView tvQuality;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvDate = itemView.findViewById(R.id.tvItemDate);
                tvCategory = itemView.findViewById(R.id.tvItemCategory);
                tvQuality = itemView.findViewById(R.id.tvItemQuality);
            }
        }
    }
}