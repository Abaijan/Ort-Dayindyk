package com.ort.prep.utils;

import com.ort.prep.database.entities.Question;
import java.util.*;

public class TestSession {

    private static TestSession instance;

    public List<Question>     questions        = new ArrayList<>();
    public List<Integer>      userAnswers      = new ArrayList<>();
    public List<Set<Integer>> userMultiAnswers = new ArrayList<>();
    public List<String>       userTextAnswers  = new ArrayList<>();

    public int     currentIndex;
    public String  subjectId;
    public String  subjectName;
    public boolean timerEnabled;
    public int     timeLimitSeconds;
    public long    startTimeMs;
    public boolean isSmartTest;

    private TestSession() {}

    public static TestSession getInstance() {
        if (instance == null) instance = new TestSession();
        return instance;
    }

    public void startNew(List<Question> questions, String subjectId, String subjectName,
                         boolean timerEnabled, int timeLimitSeconds, boolean isSmartTest) {
        this.questions        = questions;
        this.userAnswers      = new ArrayList<>();
        this.userMultiAnswers = new ArrayList<>();
        this.userTextAnswers  = new ArrayList<>();
        for (Question q : questions) {
            userAnswers.add(-1);
            userMultiAnswers.add(new HashSet<>());
            userTextAnswers.add("");
        }
        this.currentIndex     = 0;
        this.subjectId        = subjectId;
        this.subjectName      = subjectName;
        this.timerEnabled     = timerEnabled;
        this.timeLimitSeconds = timeLimitSeconds;
        this.startTimeMs      = System.currentTimeMillis();
        this.isSmartTest      = isSmartTest;
    }

    public void answerSingle(int idx) {
        if (currentIndex < userAnswers.size()) userAnswers.set(currentIndex, idx);
    }

    public void answerMulti(Set<Integer> selected) {
        if (currentIndex < userMultiAnswers.size())
            userMultiAnswers.set(currentIndex, new HashSet<>(selected));
    }

    public void answerText(String text) {
        if (currentIndex < userTextAnswers.size())
            userTextAnswers.set(currentIndex, text == null ? "" : text.trim());
    }

    public boolean isCorrect(int i) {
        if (i >= questions.size()) return false;
        Question q = questions.get(i);
        switch (q.questionType) {
            case Question.TYPE_SINGLE:
                return i < userAnswers.size() && userAnswers.get(i) == q.correctAnswer;
            case Question.TYPE_MULTIPLE:
                return i < userMultiAnswers.size()
                        && userMultiAnswers.get(i).equals(q.getCorrectAnswerSet());
            case Question.TYPE_INPUT:
                return i < userTextAnswers.size() && q.checkInputAnswer(userTextAnswers.get(i));
            default: return false;
        }
    }

    public void next() { currentIndex++; }
    public boolean isFinished() { return currentIndex >= questions.size(); }
    public Question getCurrentQuestion() {
        return currentIndex < questions.size() ? questions.get(currentIndex) : null;
    }

    public int getCorrectCount() {
        int c = 0;
        for (int i = 0; i < questions.size(); i++) if (isCorrect(i)) c++;
        return c;
    }

    public long getDurationSeconds() {
        return (System.currentTimeMillis() - startTimeMs) / 1000;
    }
}