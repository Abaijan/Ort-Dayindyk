package com.ort.prep.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import com.ort.prep.database.entities.Question;

import java.util.List;

@Dao
public interface QuestionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<Question> questions);

    @Query("SELECT * FROM questions WHERE subjectId = :subjectId ORDER BY RANDOM() LIMIT :limit")
    List<Question> getRandomBySubject(String subjectId, int limit);

    @Query("SELECT * FROM questions WHERE topicId IN (:topicIds) ORDER BY RANDOM() LIMIT :limit")
    List<Question> getRandomByTopics(List<String> topicIds, int limit);

    @Query("SELECT * FROM questions WHERE subjectId = :subjectId AND topicId = :topicId ORDER BY RANDOM() LIMIT :limit")
    List<Question> getRandomBySubjectAndTopic(String subjectId, String topicId, int limit);

    @Query("SELECT DISTINCT subjectId FROM questions")
    LiveData<List<String>> getAllSubjectIds();

    @Query("SELECT DISTINCT topicId FROM questions WHERE subjectId = :subjectId")
    List<String> getTopicsBySubject(String subjectId);

    @Query("SELECT COUNT(*) FROM questions")
    int getTotalCount();

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    List<Question> getByIds(List<Integer> ids);

    @Query("SELECT COUNT(*) FROM questions WHERE subjectId = :subjectId")
    int getCountBySubject(String subjectId);

    @Query("SELECT DISTINCT subjectName FROM questions")
    List<String> getAllSubjectNames();

    @Query("SELECT DISTINCT subjectId, subjectName, topicId, topicName FROM questions WHERE subjectId = :subjectId")
    List<TopicInfo> getTopicsForSubject(String subjectId);
}
