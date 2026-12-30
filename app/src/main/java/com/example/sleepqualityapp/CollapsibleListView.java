package com.example.sleepqualityapp;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class CollapsibleListView extends LinearLayout {

    private TextView tvTitle;
    private ImageView ivArrow;
    private LinearLayout llContainer;
    private boolean isExpanded = false;
    private List<String> items = new ArrayList<>();
    private OnItemRemovedListener onItemRemovedListener;

    public interface OnItemRemovedListener {
        void onItemRemoved(int position);
    }

    public CollapsibleListView(Context context) {
        super(context);
        init(context);
    }

    public CollapsibleListView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CollapsibleListView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_collapsible_list, this, true);

        tvTitle = findViewById(R.id.tvTitle);
        ivArrow = findViewById(R.id.ivArrow);
        llContainer = findViewById(R.id.llContainer);

        View headerView = findViewById(R.id.headerView);
        headerView.setOnClickListener(v -> toggle());

        ivArrow.setRotation(0);
        llContainer.setVisibility(GONE);
    }

    public void setTitle(String title) {
        tvTitle.setText(title);
    }

    public void setOnItemRemovedListener(OnItemRemovedListener listener) {
        this.onItemRemovedListener = listener;
    }

    public void setItems(List<String> newItems) {
        this.items = new ArrayList<>(newItems);
        refreshList();
    }

    public void addItem(String item) {
        items.add(item);
        refreshList();
    }

    public List<String> getItems() {
        return new ArrayList<>(items);
    }

    private void refreshList() {
        llContainer.removeAllViews();
        for (int i = 0; i < items.size(); i++) {
            final int position = i;
            View itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_collapsible_entry, llContainer, false);
            TextView tvEntry = itemView.findViewById(R.id.tvEntry);
            ImageView btnRemove = itemView.findViewById(R.id.btnRemove);

            tvEntry.setText(items.get(position));
            btnRemove.setOnClickListener(v -> {
                items.remove(position);
                refreshList();
                if (onItemRemovedListener != null) {
                    onItemRemovedListener.onItemRemoved(position);
                }
            });
            llContainer.addView(itemView);
        }
    }

    private void toggle() {
        isExpanded = !isExpanded;
        if (isExpanded) {
            ivArrow.animate().rotation(90).setDuration(200).start();
            llContainer.setVisibility(VISIBLE);
        } else {
            ivArrow.animate().rotation(0).setDuration(200).start();
            llContainer.setVisibility(GONE);
        }
    }
}