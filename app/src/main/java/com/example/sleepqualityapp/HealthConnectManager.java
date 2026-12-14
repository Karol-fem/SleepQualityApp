package com.example.sleepqualityapp;

import android.app.Activity;
import android.content.Context;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Set;

public class HealthConnectManager {

    public interface Callback {
        void onResult(float sleepDurationHours, int averageHeartRate);
    }

    private final HealthConnectBridge bridge;
    private ActivityResultLauncher<Set<String>> permissionLauncher;

    public HealthConnectManager(Context context) {
        this.bridge = new HealthConnectBridge(context);
    }

    public void initialize(AppCompatActivity activity) {
        try {
            if (permissionLauncher == null) {
                permissionLauncher = activity.registerForActivityResult(
                        bridge.createPermissionContract(),
                        new ActivityResultCallback<Set<String>>() {
                            @Override
                            public void onActivityResult(Set<String> result) {
                            }
                        }
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void requestPermissions(AppCompatActivity activity) {
        try {
            if (permissionLauncher == null) {
                initialize(activity);
            }
            bridge.requestPermissions(activity, permissionLauncher);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void readLastNightData(final Callback callback) {
        try {
            bridge.readLastNightData(new HealthConnectBridge.ResultListener() {
                @Override
                public void onResult(float sleepHours, int avgHeartRate) {
                    if (callback != null) {
                        callback.onResult(sleepHours, avgHeartRate);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            if (callback != null) {
                callback.onResult(0f, 0);
            }
        }
    }
}
