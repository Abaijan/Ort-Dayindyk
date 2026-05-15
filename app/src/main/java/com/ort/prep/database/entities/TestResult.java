package com.ort.prep.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "test_results")
public class TestResult {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String userId;

    @NonNull
    public String subjectId;

    @NonNull
    public String subjectName;

    public int totalQuestions;
    public int correctAnswers;
    public float scorePercent;

    public long dateTime;          // System.currentTimeMillis()

    public long durationSeconds;

    /** JSON-сериализованная карта topicId -> процент правильных */
    public String topicScoresJson;

    /** JSON-список id вопросов которые были слабыми */
    public String weakTopicsJson;

    public TestResult() {}

    public TestResult(@NonNull String subjectId, @NonNull String subjectName,
                      int totalQuestions, int correctAnswers,
                      long dateTime, long durationSeconds,
                      String topicScoresJson, String weakTopicsJson) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.scorePercent = totalQuestions > 0 ? (correctAnswers * 100f / totalQuestions) : 0;
        this.dateTime = dateTime;
        this.durationSeconds = durationSeconds;
        this.topicScoresJson = topicScoresJson;
        this.weakTopicsJson = weakTopicsJson;
    }
}
