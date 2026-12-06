package com.example.borrowbuddy;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

/**
 * MODULE 1 — Project Setup & Splash Screen
 * First screen of the app. Shows the BorrowBuddy logo and tagline
 * for 2 seconds, then moves to Login (or straight to Home when the
 * user is already logged in).
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_TIME_MS = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(this);
            Intent next = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? new Intent(this, MainActivity.class)
                    : new Intent(this, LoginActivity.class);
            startActivity(next);
            finish(); // splash is not kept in the back stack
        }, SPLASH_TIME_MS);
    }
}