package com.sportsync.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.sportsync.app.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // 2.5-second delay before navigating
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Auto-login check
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class)); // Assumes your dashboard is hosted in MainActivity
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish(); // Destroys SplashActivity so the user can't press 'back' to return to it
        }, 2500);
    }
}