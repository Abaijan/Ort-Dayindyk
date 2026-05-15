package com.ort.prep.ai;

import com.ort.prep.database.entities.Question;
import com.ort.prep.database.entities.UserProgress;
import java.util.*;

/**
 * ИИ-модуль анализа результатов тестирования.
 *
 * Алгоритм:
 * 1. Подсчитывает % правильных ответов по каждой теме
 * 2. Определяет «слабые темы» (результат < 60%)
 * 3. Формирует следующий тест: 70% из слабых тем, 30% из остальных
 * 4. Генерирует текстовую рекомендацию
 */
public class AiAnalyzer {

    public static final float WEAK_THRESHOLD = 60f;
    public static final float WEAK_TOPIC_SHARE = 0.70f;
    public static final float OTHER_TOPIC_SHARE = 0.30f;

    /**
     * Анализирует результат теста и возвращает объект AiAnalysisResult.
     *
     * @param questions  список вопросов теста (в том же порядке)
     * @param userAnswers список ответов пользователя (индексы 0-3)
     */



    public static AiAnalysisResult analyze(List<Question> questions, List<Integer> userAnswers) {
        // 1. Собираем статистику по темам
        Map<String, int[]> topicStats = new LinkedHashMap<>();
        // int[0] = correct, int[1] = total
        Map<String, String> topicNames = new LinkedHashMap<>();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int userAns = i < userAnswers.size() ? userAnswers.get(i) : -1;

            topicStats.putIfAbsent(q.topicId, new int[]{0, 0});
            topicNames.put(q.topicId, q.topicName);

            int[] stats = topicStats.get(q.topicId);
            stats[1]++; // total
            if (userAns == q.correctAnswer) {
                stats[0]++; // correct
            }
        }

        // 2. Считаем процент по темам
        Map<String, Float> topicScores = new LinkedHashMap<>();
        List<String> weakTopicIds = new ArrayList<>();
        List<String> weakTopicNames = new ArrayList<>();
        List<String> strongTopicIds = new ArrayList<>();

        for (Map.Entry<String, int[]> entry : topicStats.entrySet()) {
            String topicId = entry.getKey();
            int[] stats = entry.getValue();
            float percent = stats[1] > 0 ? (stats[0] * 100f / stats[1]) : 0f;
            topicScores.put(topicId, percent);

            if (percent < WEAK_THRESHOLD) {
                weakTopicIds.add(topicId);
                weakTopicNames.add(topicNames.get(topicId));
            } else {
                strongTopicIds.add(topicId);
            }
        }

        // 3. Общий результат
        int totalCorrect = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (i < userAnswers.size() && userAnswers.get(i) == questions.get(i).correctAnswer) {
                totalCorrect++;
            }
        }
        float totalPercent = questions.size() > 0 ? (totalCorrect * 100f / questions.size()) : 0f;

        // 4. Рекомендация
        String recommendation = buildRecommendation(weakTopicNames, totalPercent);



        return new AiAnalysisResult(
                topicScores, topicNames, weakTopicIds, weakTopicNames,
                strongTopicIds, totalPercent, recommendation
        );
    }


    /**
     * Формирует список id тем для следующего теста:
     * 70% из слабых тем, 30% из остальных.
     */
    public static List<String> buildNextTestTopics(AiAnalysisResult result,
                                                    List<String> allTopicsForSubject) {
        List<String> nextTopics = new ArrayList<>();

        if (result.weakTopicIds.isEmpty()) {
            // Если слабых тем нет — берём все
            return new ArrayList<>(allTopicsForSubject);
        }

        // Добавляем слабые темы (будут использованы с весом 70%)
        nextTopics.addAll(result.weakTopicIds);

        // Добавляем сильные темы (с весом 30%)
        for (String topicId : allTopicsForSubject) {
            if (!result.weakTopicIds.contains(topicId)) {
                nextTopics.add(topicId);
            }
        }

        return nextTopics;
    }

    /**
     * Взвешенная выборка вопросов для следующего теста.
     * 70% из слабых тем, 30% из остальных.
     */
    public static List<Question> buildWeightedNextTest(
            List<Question> weakQuestions,
            List<Question> otherQuestions,
            int totalCount) {

        List<Question> result = new ArrayList<>();
        int weakCount = Math.round(totalCount * WEAK_TOPIC_SHARE);
        int otherCount = totalCount - weakCount;

        // Перемешиваем
        Collections.shuffle(weakQuestions);
        Collections.shuffle(otherQuestions);

        // Берём нужное количество
        int takeWeak = Math.min(weakCount, weakQuestions.size());
        int takeOther = Math.min(otherCount, otherQuestions.size());

        // Если слабых вопросов не хватает — добираем из остальных
        if (takeWeak < weakCount) {
            takeOther = Math.min(totalCount - takeWeak, otherQuestions.size());
        }

        result.addAll(weakQuestions.subList(0, takeWeak));
        result.addAll(otherQuestions.subList(0, takeOther));
        Collections.shuffle(result);

        return result;
    }

    /**
     * Обновляет прогресс пользователя по темам.
     */
    public static List<UserProgress> updateProgress(
            List<UserProgress> existingProgress,
            List<Question> questions,
            List<Integer> userAnswers) {

        Map<String, UserProgress> progressMap = new HashMap<>();
        for (UserProgress p : existingProgress) {
            progressMap.put(p.topicId, p);
        }

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int userAns = i < userAnswers.size() ? userAnswers.get(i) : -1;
            boolean isCorrect = userAns == q.correctAnswer;

            UserProgress progress = progressMap.get(q.topicId);
            if (progress == null) {
                progress = new UserProgress(q.subjectId, q.topicId, q.subjectName, q.topicName);
                progressMap.put(q.topicId, progress);
            }
            progress.updateWithAnswer(isCorrect);
        }

        return new ArrayList<>(progressMap.values());
    }

    private static String buildRecommendation(List<String> weakTopicNames, float totalPercent) {
        StringBuilder sb = new StringBuilder();

        if (totalPercent >= 80f) {
            sb.append("Отличный результат! ");
        } else if (totalPercent >= 60f) {
            sb.append("Неплохой результат. ");
        } else {
            sb.append("Есть над чем поработать. ");
        }

        if (!weakTopicNames.isEmpty()) {
            sb.append("Обратите особое внимание на темы: ");
            sb.append(String.join(", ", weakTopicNames));
            sb.append(". Следующий тест будет сформирован с акцентом на эти темы.");
        } else {
            sb.append("По всем темам показаны хорошие результаты. Продолжайте в том же духе!");
        }

        return sb.toString();
    }

    // --- Вспомогательный класс результата анализа ---

    public static class AiAnalysisResult {
        public final Map<String, Float> topicScores;      // topicId -> %
        public final Map<String, String> topicNames;       // topicId -> name
        public final List<String> weakTopicIds;
        public final List<String> weakTopicNames;
        public final List<String> strongTopicIds;
        public final float totalPercent;
        public final String recommendation;

        public AiAnalysisResult(Map<String, Float> topicScores,
                                Map<String, String> topicNames,
                                List<String> weakTopicIds,
                                List<String> weakTopicNames,
                                List<String> strongTopicIds,
                                float totalPercent,
                                String recommendation) {
            this.topicScores = topicScores;
            this.topicNames = topicNames;
            this.weakTopicIds = weakTopicIds;
            this.weakTopicNames = weakTopicNames;
            this.strongTopicIds = strongTopicIds;
            this.totalPercent = totalPercent;
            this.recommendation = recommendation;
        }
    }
}
