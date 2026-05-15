package com.ort.prep.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.ort.prep.R;
import com.ort.prep.ui.home.MainActivity;
import com.ort.prep.utils.PrefsManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvSkip;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        prefs = new PrefsManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvSkip = findViewById(R.id.tvSkip);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> login());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        tvSkip.setOnClickListener(v -> {
            // Гостевой вход — анонимная авторизация Firebase
            progressBar.setVisibility(View.VISIBLE);
            mAuth.signInAnonymously().addOnCompleteListener(task -> {
                progressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    prefs.setLoggedIn(true,
                            mAuth.getCurrentUser().getUid(),
                            "Гость", "");
                    goToMain();
                } else {
                    // Оффлайн-режим
                    prefs.setLoggedIn(true, "local_user", "Гость", "");
                    goToMain();
                }
            });
        });
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Введите email");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("Минимум 6 символов");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    btnLogin.setEnabled(true);
                    if (task.isSuccessful()) {
                        prefs.setLoggedIn(true,
                                mAuth.getCurrentUser().getUid(),
                                mAuth.getCurrentUser().getDisplayName() != null ?
                                        mAuth.getCurrentUser().getDisplayName() : "Пользователь",
                                email);
                        goToMain();
                    } else {
                        Toast.makeText(this,
                                "Ошибка: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
