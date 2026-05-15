package com.ort.prep.ui.progress;

import android.app.Application;
import androidx.lifecycle.*;

import com.ort.prep.database.entities.TestResult;
import com.ort.prep.database.entities.UserProgress;
import com.ort.prep.database.AppDatabase;

import java.util.List;

public class ProgressViewModel extends AndroidViewModel {

    private final AppDatabase db;

    public ProgressViewModel(Application application) {
        super(application);
        db = AppDatabase.getInstance(application);
    }

    public LiveData<List<UserProgress>> getAllProgress() {
        return db.userProgressDao().getAllProgressSortedByMastery();
    }

    public LiveData<List<TestResult>> getRecentResults() {
        return db.testResultDao().getRecentResults(20);
    }

    public LiveData<List<UserProgress>> getWeakTopics() {
        return db.userProgressDao().getWeakTopics();
    }
}
