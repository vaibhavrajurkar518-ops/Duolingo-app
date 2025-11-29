package com.cscorner.duolingo2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 1500; // 1.5 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash1); // ✅ Ensure this layout exists

        new Handler().postDelayed(() -> {
            // 🔹 Check manual login session (stored in SharedPreferences)
            SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            boolean isLoggedIn = prefs.getBoolean("islogin", false);

            Intent intent;
            if (isLoggedIn) {
                // ✅ Already logged in → Go directly to Home
                intent = new Intent(SplashActivity.this, HomeActivity.class);
            } else {
                // ❌ Not logged in → Go to Login
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }

            // 🔒 Prevent going back to splash
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();

        }, SPLASH_DURATION);
    }
}
