package com.ort.prep.ui.home;

import android.app.Application;
import androidx.lifecycle.*;
import com.ort.prep.database.AppDatabase;
import com.ort.prep.database.entities.TestResult;

public class HomeViewModel extends AndroidViewModel {

    private final AppDatabase db;
    private final LiveData<java.util.List<TestResult>> allResults;

    public HomeViewModel(Application application) {
        super(application);
        db = AppDatabase.getInstance(application);
        allResults = db.testResultDao().getRecentResults(50);
    }

    public LiveData<Integer> getTotalTests() {
        return Transformations.map(allResults, list -> list != null ? list.size() : 0);
    }

    public LiveData<TestResult> getLastResult() {
        return Transformations.map(allResults, list -> {
            if (list != null && !list.isEmpty()) return list.get(0);
            return null;
        });
    }
}
