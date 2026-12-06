package com.example.borrowbuddy;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.borrowbuddy.ui.HomeFragment;
import com.example.borrowbuddy.ui.MyRentalsFragment;
import com.example.borrowbuddy.ui.ProfileFragment;
import com.example.borrowbuddy.ui.SearchFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * MODULE 4 — Home Screen & Navigation
 * Hosts the Bottom Navigation Bar with four sections:
 * Home, Search, My Rentals and Profile.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Open the Home screen first
        if (savedInstanceState == null) {
            openFragment(new HomeFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int id = item.getItemId();
            if (id == R.id.nav_search) {
                fragment = new SearchFragment();
            } else if (id == R.id.nav_rentals) {
                fragment = new MyRentalsFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            } else {
                fragment = new HomeFragment();
            }
            openFragment(fragment);
            return true;
        });
    }

    private void openFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}