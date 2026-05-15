package com.ort.prep.ui.results;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.ort.prep.R;
import com.ort.prep.ai.AiAnalyzer;
import com.ort.prep.ai.DeepSeekClient;
import com.ort.prep.database.AppDatabase;
import com.ort.prep.database.entities.TestResult;
import com.ort.prep.database.entities.UserProgress;
import com.ort.prep.ui.home.MainActivity;
import com.ort.prep.ui.test.SubjectSelectActivity;
import com.ort.prep.utils.TestSession;
import java.util.*;

public class ResultActivity extends AppCompatActivity {

    private TestSession session;
    private AppDatabase db;
    private AiAnalyzer.AiAnalysisResult analysisResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        session = TestSession.getInstance();
        db = AppDatabase.getInstance(this);

        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvScoreLabel = findViewById(R.id.tvScoreLabel);
        TextView tvCorrect = findViewById(R.id.tvCorrect);
        TextView tvRecommendation = findViewById(R.id.tvRecommendation);
        RecyclerView rvTopics = findViewById(R.id.rvTopicScores);
        Button btnReview = findViewById(R.id.btnReview);
        Button btnNextTest = findViewById(R.id.btnNextTest);
        Button btnHome = findViewById(R.id.btnHome);
        LinearLayout layoutWeakTopics = findViewById(R.id.layoutWeakTopics);
        TextView tvWeakTopicsTitle = findViewById(R.id.tvWeakTopicsTitle);
        LinearLayout llWeakTopicsList = findViewById(R.id.llWeakTopicsList);

        // ИИ-анализ
        analysisResult = AiAnalyzer.analyze(session.questions, session.userAnswers);

        // Показываем результат
        int percent = Math.round(analysisResult.totalPercent);
        tvScore.setText(percent + "%");
        tvCorrect.setText(session.getCorrectCount() + " из " + session.questions.size() + " правильно");

        // Цвет в зависимости от результата
        int color;
        String label;
        if (percent >= 80) {
            color = ContextCompat.getColor(this, R.color.correct_green);
            label = "Отлично!";
        } else if (percent >= 60) {
            color = ContextCompat.getColor(this, R.color.accent_blue);
            label = "Хорошо";
        } else if (percent >= 40) {
            color = Color.parseColor("#FF9800");
            label = "Удовлетворительно";
        } else {
            color = ContextCompat.getColor(this, R.color.wrong_red);
            label = "Нужно больше практики";
        }
        tvScore.setTextColor(color);
        tvScoreLabel.setText(label);

        // Сначала показываем локальную рекомендацию
        tvRecommendation.setText(analysisResult.recommendation);

        // Затем запрашиваем у DeepSeek (заменит локальную когда придёт ответ)
        String weakTopics = String.join(", ", analysisResult.weakTopicNames);
        DeepSeekClient.getRecommendation(weakTopics, analysisResult.totalPercent, new DeepSeekClient.Callback() {
            @Override
            public void onResult(String response) {
                runOnUiThread(() -> tvRecommendation.setText(response));
            }

            @Override
            public void onError(String error) {
                // Оставляем локальную рекомендацию, ничего не меняем
            }
        });

        // Слабые темы
        if (!analysisResult.weakTopicIds.isEmpty()) {
            layoutWeakTopics.setVisibility(View.VISIBLE);
            tvWeakTopicsTitle.setText("Слабые темы (" + analysisResult.weakTopicIds.size() + "):");
            llWeakTopicsList.removeAllViews();
            for (int i = 0; i < analysisResult.weakTopicIds.size(); i++) {
                String topicName = analysisResult.weakTopicNames.get(i);
                Float score = analysisResult.topicScores.get(analysisResult.weakTopicIds.get(i));
                TextView tv = new TextView(this);
                tv.setText("• " + topicName + " — " + Math.round(score != null ? score : 0) + "%");
                tv.setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
                tv.setTextSize(14f);
                tv.setPadding(0, 4, 0, 4);
                llWeakTopicsList.addView(tv);
            }
        } else {
            layoutWeakTopics.setVisibility(View.GONE);
        }

        // Таблица тем
        rvTopics.setLayoutManager(new LinearLayoutManager(this));
        TopicScoreAdapter adapter = new TopicScoreAdapter(
                analysisResult.topicScores, analysisResult.topicNames);
        rvTopics.setAdapter(adapter);

        // Кнопки
        btnReview.setOnClickListener(v ->
                startActivity(new Intent(this, ReviewActivity.class)));

        btnNextTest.setOnClickListener(v -> {
            Intent intent = new Intent(this, SubjectSelectActivity.class);
            intent.putExtra("smart_mode", !analysisResult.weakTopicIds.isEmpty());
            startActivity(intent);
            finish();
        });

        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        // Сохраняем результат в БД
        saveResultToDb();
    }

    private void saveResultToDb() {
        Gson gson = new Gson();
        String topicScoresJson = gson.toJson(analysisResult.topicScores);
        String weakTopicsJson = gson.toJson(analysisResult.weakTopicIds);

        TestResult result = new TestResult(
                session.subjectId, session.subjectName,
                session.questions.size(), session.getCorrectCount(),
                System.currentTimeMillis(), session.getDurationSeconds(),
                topicScoresJson, weakTopicsJson
        );

        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.testResultDao().insert(result);

            // Обновляем прогресс по темам
            List<UserProgress> existing = db.userProgressDao().getAllProgressSync();
            List<UserProgress> updated = AiAnalyzer.updateProgress(
                    existing, session.questions, session.userAnswers);
            for (UserProgress p : updated) {
                db.userProgressDao().insertOrUpdate(p);
            }
        });
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MainActivity.class));
        finishAffinity();
    }
}