package com.ort.prep.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.ort.prep.database.entities.UserProgress;
import java.util.List;

@Dao
public interface UserProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(UserProgress progress);

    @Update
    void update(UserProgress progress);

    @Query("SELECT * FROM user_progress WHERE subjectId = :subjectId")
    LiveData<List<UserProgress>> getProgressBySubject(String subjectId);

    @Query("SELECT * FROM user_progress WHERE subjectId = :subjectId AND topicId = :topicId")
    UserProgress getProgress(String subjectId, String topicId);

    @Query("SELECT * FROM user_progress WHERE masteryPercent < 60 AND totalAttempts >= 3")
    LiveData<List<UserProgress>> getWeakTopics();

    @Query("SELECT * FROM user_progress WHERE subjectId = :subjectId AND masteryPercent < 60 AND totalAttempts >= 3")
    List<UserProgress> getWeakTopicsForSubject(String subjectId);

    @Query("SELECT * FROM user_progress ORDER BY masteryPercent ASC")
    LiveData<List<UserProgress>> getAllProgressSortedByMastery();

    @Query("SELECT * FROM user_progress")
    List<UserProgress> getAllProgressSync();

    @Query("DELETE FROM user_progress")
    void deleteAll();
}
