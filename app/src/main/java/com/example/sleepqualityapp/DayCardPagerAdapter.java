package com.example.sleepqualityapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class DayCardPagerAdapter extends FragmentStateAdapter {

    private SubjectiveFragment subjectiveFragment;
    private DeviceFragment deviceFragment;

    public DayCardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            subjectiveFragment = new SubjectiveFragment();
            return subjectiveFragment;
        } else {
            deviceFragment = new DeviceFragment();
            return deviceFragment;
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }

    public SubjectiveFragment getSubjectiveFragment() {
        return subjectiveFragment;
    }

    public DeviceFragment getDeviceFragment() {
        return deviceFragment;
    }
}