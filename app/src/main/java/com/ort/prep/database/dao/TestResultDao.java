package com.ort.prep.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.ort.prep.database.entities.TestResult;
import java.util.List;

@Dao
public interface TestResultDao {

    @Insert
    long insert(TestResult result);

    @Query("SELECT * FROM test_results ORDER BY dateTime DESC")
    LiveData<List<TestResult>> getAllResults();

    @Query("SELECT * FROM test_results ORDER BY dateTime DESC LIMIT :limit")
    LiveData<List<TestResult>> getRecentResults(int limit);

    @Query("SELECT * FROM test_results WHERE subjectId = :subjectId ORDER BY dateTime DESC")
    LiveData<List<TestResult>> getResultsBySubject(String subjectId);

    @Query("SELECT * FROM test_results ORDER BY dateTime DESC LIMIT 1")
    TestResult getLastResult();

    @Query("SELECT AVG(scorePercent) FROM test_results WHERE subjectId = :subjectId")
    float getAverageScoreForSubject(String subjectId);

    @Query("SELECT COUNT(*) FROM test_results")
    int getTotalTestCount();

    @Query("DELETE FROM test_results")
    void deleteAll();
}
