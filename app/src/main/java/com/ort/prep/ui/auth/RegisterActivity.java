package com.ort.prep.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.ort.prep.R;
import com.ort.prep.ui.home.MainActivity;
import com.ort.prep.utils.PrefsManager;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etPasswordConfirm;
    private Button btnRegister;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        prefs = new PrefsManager(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPasswordConfirm = findViewById(R.id.etPasswordConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);

        btnRegister.setOnClickListener(v -> register());

        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private void register() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etPasswordConfirm.getText().toString().trim();

        if (TextUtils.isEmpty(name)) { etName.setError("Введите имя"); return; }
        if (TextUtils.isEmpty(email)) { etEmail.setError("Введите email"); return; }
        if (password.length() < 6) { etPassword.setError("Минимум 6 символов"); return; }
        if (!password.equals(confirm)) { etPasswordConfirm.setError("Пароли не совпадают"); return; }

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(name).build();
                        mAuth.getCurrentUser().updateProfile(profileUpdates).addOnCompleteListener(t -> {
                            progressBar.setVisibility(View.GONE);
                            prefs.setLoggedIn(true, mAuth.getCurrentUser().getUid(), name, email);
                            startActivity(new Intent(this, MainActivity.class));
                            finishAffinity();
                        });
                    } else {
                        progressBar.setVisibility(View.GONE);
                        btnRegister.setEnabled(true);
                        Toast.makeText(this,
                                "Ошибка: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
