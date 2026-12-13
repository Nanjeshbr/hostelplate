package com.hostelplate.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.hostelplate.app.R;
import com.hostelplate.app.repo.AuthRepository;

public class SplashActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean in = new AuthRepository().isLoggedIn();
            startActivity(new Intent(this, in ? MainActivity.class : LoginActivity.class));
            finish();
        }, 1400);
    }
}
