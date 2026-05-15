package com.ort.prep.ui;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;
import com.ort.prep.utils.LocaleHelper;

/**
 * Базовый класс для всех Activity.
 * Применяет сохранённый язык перед созданием каждого экрана.
 * Все Activity должны наследоваться от BaseActivity вместо AppCompatActivity.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.applyStoredLocale(newBase));
    }
}
