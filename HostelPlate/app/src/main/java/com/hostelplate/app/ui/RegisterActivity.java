package com.hostelplate.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hostelplate.app.R;
import com.hostelplate.app.repo.AuthRepository;
import com.hostelplate.app.util.Callback;

public class RegisterActivity extends AppCompatActivity {
    private final String[] roles = {"mess", "student", "ngo"};

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);
        EditText name = findViewById(R.id.etName), email = findViewById(R.id.etEmail), phone = findViewById(R.id.etPhone),
                pass = findViewById(R.id.etPass), org = findViewById(R.id.etOrg);
        Spinner sp = findViewById(R.id.spRole);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Mess manager", "Student", "NGO / Volunteer"}));
        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String n = name.getText().toString().trim(), e = email.getText().toString().trim(),
                    p = pass.getText().toString(), o = org.getText().toString().trim();
            if (n.isEmpty() || e.isEmpty() || o.isEmpty() || p.length() < 6) {
                Toast.makeText(this, "Fill all fields (password: 6+ characters)", Toast.LENGTH_SHORT).show(); return;
            }
            new AuthRepository().register(n, e, p, phone.getText().toString().trim(), roles[sp.getSelectedItemPosition()], o,
                    new Callback<Void>() {
                        @Override public void onSuccess(Void r) {
                            startActivity(new Intent(RegisterActivity.this, MainActivity.class)); finishAffinity();
                        }
                        @Override public void onError(String m) { Toast.makeText(RegisterActivity.this, m, Toast.LENGTH_LONG).show(); }
                    });
        });
    }
}
