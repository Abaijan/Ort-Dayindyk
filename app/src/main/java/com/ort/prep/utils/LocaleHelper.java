package com.ort.prep.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import java.util.Locale;

/**
 * Утилита для смены языка приложения во время выполнения.
 *
 * Использование:
 *   LocaleHelper.setLocale(context, "ru");  // русский
 *   LocaleHelper.setLocale(context, "ky");  // кыргызский
 *   LocaleHelper.setLocale(context, "en");  // английский
 *
 * После вызова нужно пересоздать Activity: activity.recreate()
 */
public class LocaleHelper {

    public static final String LANG_RU = "ru";
    public static final String LANG_KY = "ky";
    public static final String LANG_EN = "en";

    /**
     * Применяет выбранный язык к контексту и сохраняет в SharedPreferences.
     * Вызывать в attachBaseContext каждой Activity.
     */
    public static Context setLocale(Context context, String language) {
        // Сохраняем выбранный язык
        new PrefsManager(context).setLanguage(language);
        return updateResources(context, language);
    }

    /**
     * Применяет сохранённый язык. Вызывать в attachBaseContext.
     */
    public static Context applyStoredLocale(Context context) {
        String lang = new PrefsManager(context).getLanguage();
        if (lang == null || lang.isEmpty()) lang = LANG_RU;
        return updateResources(context, lang);
    }

    private static Context updateResources(Context context, String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration config = new Configuration(resources.getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale);
            return context.createConfigurationContext(config);
        } else {
            config.locale = locale;
            resources.updateConfiguration(config, resources.getDisplayMetrics());
            return context;
        }
    }

    /** Возвращает текущий язык из preferences */
    public static String getCurrentLanguage(Context context) {
        String lang = new PrefsManager(context).getLanguage();
        return (lang != null && !lang.isEmpty()) ? lang : LANG_RU;
    }

    /** Возвращает читаемое название языка */
    public static String getLanguageDisplayName(String code) {
        switch (code) {
            case LANG_KY: return "Кыргызча";
            case LANG_EN: return "English";
            default:      return "Русский";
        }
    }
}
