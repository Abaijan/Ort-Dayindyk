package com.ort.prep.database.entities;

import androidx.room.Entity;
import androidx.annotation.NonNull;

@Entity(tableName = "user_progress",
        primaryKeys = {"subjectId", "topicId"})
public class UserProgress {

    @NonNull
    public String subjectId;

    @NonNull
    public String topicId;

    @NonNull
    public String subjectName;

    @NonNull
    public String topicName;

    public int totalAttempts;
    public int correctAttempts;
    public float masteryPercent;   // correctAttempts / totalAttempts * 100

    public long lastUpdated;

    public UserProgress() {}

    public UserProgress(@NonNull String subjectId, @NonNull String topicId,
                        @NonNull String subjectName, @NonNull String topicName) {
        this.subjectId = subjectId;
        this.topicId = topicId;
        this.subjectName = subjectName;
        this.topicName = topicName;
        this.totalAttempts = 0;
        this.correctAttempts = 0;
        this.masteryPercent = 0;
        this.lastUpdated = System.currentTimeMillis();
    }

    public void updateWithAnswer(boolean isCorrect) {
        totalAttempts++;
        if (isCorrect) correctAttempts++;
        masteryPercent = totalAttempts > 0 ? (correctAttempts * 100f / totalAttempts) : 0;
        lastUpdated = System.currentTimeMillis();
    }

    public boolean isWeak() {
        return totalAttempts >= 3 && masteryPercent < 60f;
    }
}
