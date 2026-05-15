package com.ort.prep.database;

import android.content.Context;
import androidx.room.*;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.ort.prep.database.dao.QuestionDao;
import com.ort.prep.database.dao.TestResultDao;
import com.ort.prep.database.dao.UserProgressDao;
import com.ort.prep.database.entities.Question;
import com.ort.prep.database.entities.TestResult;
import com.ort.prep.database.entities.UserProgress;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Question.class, TestResult.class, UserProgress.class},
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract QuestionDao questionDao();
    public abstract TestResultDao testResultDao();
    public abstract UserProgressDao userProgressDao();

    private static volatile AppDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    Context appContext = context.getApplicationContext();
                    INSTANCE = Room.databaseBuilder(
                                    appContext,
                                    AppDatabase.class,
                                    "ort_database")
                            .fallbackToDestructiveMigration()
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@androidx.annotation.NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);

                                    databaseWriteExecutor.execute(() -> {
                                        try {
                                            // К этому моменту INSTANCE уже присвоен из .build()
                                            // На случай race condition добавляем null check
                                            AppDatabase database = INSTANCE;
                                            if (database != null) {
                                                database.questionDao()
                                                        .insertAll(QuestionBank.getAllQuestions());
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}