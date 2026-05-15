package com.ort.prep.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "questions")
public class Question {

    // ─── типы вопросов ───────────────────────────────────────
    public static final int TYPE_SINGLE   = 0;  // один правильный ответ (RadioButton)
    public static final int TYPE_MULTIPLE = 1;  // несколько правильных  (CheckBox)
    public static final int TYPE_INPUT    = 2;  // открытый ввод текста  (EditText)

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull public String subjectId;
    @NonNull public String topicId;
    @NonNull public String subjectName;
    @NonNull public String topicName;
    @NonNull public String questionText;

    // Варианты ответа (для TYPE_INPUT — не используются, можно оставить пустыми)
    public String optionA;
    public String optionB;
    public String optionC;
    public String optionD;

    // Один правильный (TYPE_SINGLE): 0=A,1=B,2=C,3=D; для других типов = -1
    public int correctAnswer;

    // Несколько правильных (TYPE_MULTIPLE): храним как "0,2" или "1,3" и т.д.
    // Для TYPE_SINGLE и TYPE_INPUT — null
    public String correctAnswers;

    // Правильный текстовый ответ (TYPE_INPUT) — сравниваем без учёта регистра и пробелов
    public String correctInputAnswer;

    public String explanation;
    public int    difficulty;

    // ТИП вопроса: TYPE_SINGLE / TYPE_MULTIPLE / TYPE_INPUT
    public int questionType;

    public Question() {}

    // ─── Конструктор для TYPE_SINGLE (как было раньше) ───────
    public Question(@NonNull String subjectId, @NonNull String topicId,
                    @NonNull String subjectName, @NonNull String topicName,
                    @NonNull String questionText,
                    @NonNull String optionA, @NonNull String optionB,
                    @NonNull String optionC, @NonNull String optionD,
                    int correctAnswer, String explanation, int difficulty) {
        this.subjectId    = subjectId;
        this.topicId      = topicId;
        this.subjectName  = subjectName;
        this.topicName    = topicName;
        this.questionText = questionText;
        this.optionA      = optionA;
        this.optionB      = optionB;
        this.optionC      = optionC;
        this.optionD      = optionD;
        this.correctAnswer       = correctAnswer;
        this.correctAnswers      = null;
        this.correctInputAnswer  = null;
        this.explanation  = explanation;
        this.difficulty   = difficulty;
        this.questionType = TYPE_SINGLE;
    }

    // ─── Конструктор для TYPE_MULTIPLE ───────────────────────
    // correctAnswersStr: например "0,2" (A и C правильные)
    public Question(@NonNull String subjectId, @NonNull String topicId,
                    @NonNull String subjectName, @NonNull String topicName,
                    @NonNull String questionText,
                    @NonNull String optionA, @NonNull String optionB,
                    @NonNull String optionC, @NonNull String optionD,
                    @NonNull String correctAnswersStr,
                    String explanation, int difficulty) {
        this.subjectId    = subjectId;
        this.topicId      = topicId;
        this.subjectName  = subjectName;
        this.topicName    = topicName;
        this.questionText = questionText;
        this.optionA      = optionA;
        this.optionB      = optionB;
        this.optionC      = optionC;
        this.optionD      = optionD;
        this.correctAnswer      = -1;
        this.correctAnswers     = correctAnswersStr;
        this.correctInputAnswer = null;
        this.explanation  = explanation;
        this.difficulty   = difficulty;
        this.questionType = TYPE_MULTIPLE;
    }

    // ─── Конструктор для TYPE_INPUT ──────────────────────────
    public Question(@NonNull String subjectId, @NonNull String topicId,
                    @NonNull String subjectName, @NonNull String topicName,
                    @NonNull String questionText,
                    @NonNull String correctInputAnswer,
                    String explanation, int difficulty) {
        this.subjectId    = subjectId;
        this.topicId      = topicId;
        this.subjectName  = subjectName;
        this.topicName    = topicName;
        this.questionText = questionText;
        this.optionA      = null;
        this.optionB      = null;
        this.optionC      = null;
        this.optionD      = null;
        this.correctAnswer      = -1;
        this.correctAnswers     = null;
        this.correctInputAnswer = correctInputAnswer;
        this.explanation  = explanation;
        this.difficulty   = difficulty;
        this.questionType = TYPE_INPUT;
    }

    // ─── Хелперы ─────────────────────────────────────────────

    /** Возвращает Set правильных индексов для TYPE_MULTIPLE */
    public java.util.Set<Integer> getCorrectAnswerSet() {
        java.util.Set<Integer> set = new java.util.HashSet<>();
        if (correctAnswers == null || correctAnswers.isEmpty()) return set;
        for (String part : correctAnswers.split(",")) {
            try { set.add(Integer.parseInt(part.trim())); }
            catch (NumberFormatException ignored) {}
        }
        return set;
    }

    /** Проверить пользовательский текстовый ответ (без учёта регистра/пробелов) */
    public boolean checkInputAnswer(String userInput) {
        if (correctInputAnswer == null || userInput == null) return false;
        return correctInputAnswer.trim().equalsIgnoreCase(userInput.trim());
    }

    public String getOptionByIndex(int index) {
        switch (index) {
            case 0: return optionA;
            case 1: return optionB;
            case 2: return optionC;
            case 3: return optionD;
            default: return "";
        }
    }
}