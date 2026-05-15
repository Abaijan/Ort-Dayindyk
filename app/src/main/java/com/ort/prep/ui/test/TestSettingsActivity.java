package com.ort.prep.ui.test;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import com.ort.prep.R;
import com.ort.prep.database.AppDatabase;
import com.ort.prep.database.entities.Question;
import com.ort.prep.database.entities.UserProgress;
import com.ort.prep.utils.PrefsManager;
import com.ort.prep.utils.TestSession;
import com.ort.prep.ai.AiAnalyzer;
import java.util.*;

public class TestSettingsActivity extends AppCompatActivity {

    private String subjectId, subjectName;
    private boolean smartMode;
    private RadioGroup rgQuestionCount, rgTimer;
    private SwitchCompat swTimer;
    private Button btnStart;
    private TextView tvSubjectTitle;
    private PrefsManager prefs;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        subjectId = getIntent().getStringExtra("subject_id");
        subjectName = getIntent().getStringExtra("subject_name");
        smartMode = getIntent().getBooleanExtra("smart_mode", false);

        prefs = new PrefsManager(this);
        db = AppDatabase.getInstance(this);

        tvSubjectTitle = findViewById(R.id.tvSubjectTitle);
        rgQuestionCount = findViewById(R.id.rgQuestionCount);
        swTimer = findViewById(R.id.swTimer);
        btnStart = findViewById(R.id.btnStart);

        tvSubjectTitle.setText(subjectName);
        getSupportActionBar().setTitle("Настройки теста");

        // Default selections
        rgQuestionCount.check(R.id.rb20);

        btnStart.setOnClickListener(v -> startTest());
    }

    private void startTest() {
        int questionCount = getSelectedQuestionCount();
        boolean timerEnabled = swTimer.isChecked();
        int timerSeconds = timerEnabled ? 60 : 0;

        btnStart.setEnabled(false);
        btnStart.setText("Загрузка...");

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Question> questions;

            if (smartMode) {
                // ИИ-режим: 70% из слабых тем, 30% из остальных
                List<UserProgress> weakProgress = db.userProgressDao()
                        .getWeakTopicsForSubject(subjectId);

                List<String> weakTopicIds = new ArrayList<>();
                for (UserProgress p : weakProgress) {
                    weakTopicIds.add(p.topicId);
                }

                List<String> allTopicIds = db.questionDao().getTopicsBySubject(subjectId);

                if (weakTopicIds.isEmpty()) {
                    // Нет слабых тем — обычный тест
                    questions = db.questionDao().getRandomBySubject(subjectId, questionCount);
                } else {
                    int weakCount = Math.round(questionCount * 0.7f);
                    int otherCount = questionCount - weakCount;

                    List<Question> weakQuestions = db.questionDao().getRandomByTopics(weakTopicIds, weakCount * 2);
                    List<String> otherTopicIds = new ArrayList<>(allTopicIds);
                    otherTopicIds.removeAll(weakTopicIds);

                    List<Question> otherQuestions = otherTopicIds.isEmpty()
                            ? new ArrayList<>()
                            : db.questionDao().getRandomByTopics(otherTopicIds, otherCount * 2);

                    questions = AiAnalyzer.buildWeightedNextTest(weakQuestions, otherQuestions, questionCount);
                }
            } else {
                questions = db.questionDao().getRandomBySubject(subjectId, questionCount);
            }

            final List<Question> finalQuestions = questions;
            runOnUiThread(() -> {
                btnStart.setEnabled(true);
                btnStart.setText("Начать тест");

                if (finalQuestions.isEmpty()) {
                    Toast.makeText(this, "Вопросы не найдены для этого предмета", Toast.LENGTH_SHORT).show();
                    return;
                }

                TestSession session = TestSession.getInstance();
                session.startNew(finalQuestions, subjectId, subjectName,
                        timerEnabled, timerSeconds, smartMode);

                startActivity(new Intent(this, TestActivity.class));
            });
        });
    }

    private int getSelectedQuestionCount() {
        int checkedId = rgQuestionCount.getCheckedRadioButtonId();
        if (checkedId == R.id.rb10) return 10;
        if (checkedId == R.id.rb30) return 30;
        return 20; // default
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
