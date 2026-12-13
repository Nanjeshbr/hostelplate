package com.hostelplate.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hostelplate.app.R;
import com.hostelplate.app.repo.AuthRepository;
import com.hostelplate.app.util.Callback;

public class LoginActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);
        EditText email = findViewById(R.id.etEmail), pass = findViewById(R.id.etPass);
        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String e = email.getText().toString().trim(), p = pass.getText().toString();
            if (e.isEmpty() || p.isEmpty()) { Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show(); return; }
            new AuthRepository().login(e, p, new Callback<Void>() {
                @Override public void onSuccess(Void r) {
                    startActivity(new Intent(LoginActivity.this, MainActivity.class)); finish();
                }
                @Override public void onError(String m) { Toast.makeText(LoginActivity.this, m, Toast.LENGTH_LONG).show(); }
            });
        });
        findViewById(R.id.tvRegister).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }
}
