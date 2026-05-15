package com.ort.prep.ui.test;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ort.prep.R;

public class SubjectSelectActivity extends AppCompatActivity {

    private RecyclerView rvSubjects;
    private ProgressBar progressBar;
    private boolean smartMode = false;

    private static final String[][] SUBJECTS = {
        {"math", "Математика", "📐"},
        {"physics", "Физика", "⚡"},
        {"chemistry", "Химия", "🧪"},
        {"biology", "Биология", "🌿"},
        {"history_kg", "История КР", "🏔"},
        {"russian_lang", "Русский язык", "📝"},

    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_select);
//
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Выбор предмета");

        smartMode = getIntent().getBooleanExtra("smart_mode", false);

        rvSubjects = findViewById(R.id.rvSubjects);
        progressBar = findViewById(R.id.progressBar);

        rvSubjects.setLayoutManager(new GridLayoutManager(this, 2));

        SubjectAdapter adapter = new SubjectAdapter(SUBJECTS, (subjectId, subjectName) -> {
            Intent intent = new Intent(this, TestSettingsActivity.class);
            intent.putExtra("subject_id", subjectId);
            intent.putExtra("subject_name", subjectName);
            intent.putExtra("smart_mode", smartMode);
            startActivity(intent);
        });

        rvSubjects.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
