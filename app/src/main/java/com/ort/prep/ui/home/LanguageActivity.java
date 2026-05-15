package com.ort.prep.ui.home;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.ort.prep.R;
import com.ort.prep.ui.BaseActivity;
import com.ort.prep.utils.LocaleHelper;

public class LanguageActivity extends BaseActivity {

    private static final String[][] LANGUAGES = {
        {LocaleHelper.LANG_RU, "Русский",   "🇷🇺", "Russian"},
        {LocaleHelper.LANG_KY, "Кыргызча",  "🇰🇬", "Kyrgyz"},
        {LocaleHelper.LANG_EN, "English",   "🇬🇧", "English"},
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        String currentLang = LocaleHelper.getCurrentLanguage(this);

        // Toolbar back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        LinearLayout container = findViewById(R.id.langContainer);

        for (String[] lang : LANGUAGES) {
            String code    = lang[0];
            String name    = lang[1];
            String flag    = lang[2];
            String subname = lang[3];
            boolean selected = code.equals(currentLang);

            View itemView = getLayoutInflater().inflate(R.layout.item_language, container, false);

            TextView tvFlag    = itemView.findViewById(R.id.tvFlag);
            TextView tvName    = itemView.findViewById(R.id.tvLangName);
            TextView tvSub     = itemView.findViewById(R.id.tvLangSub);
            View     checkmark = itemView.findViewById(R.id.viewCheckmark);
            CardView card      = itemView.findViewById(R.id.cardLang);

            tvFlag.setText(flag);
            tvName.setText(name);
            tvSub.setText(subname);
            checkmark.setVisibility(selected ? View.VISIBLE : View.GONE);

            // Highlight selected card
            if (selected) {
                card.setCardBackgroundColor(getColor(R.color.primary_light) & 0x33FFFFFF | 0xFFE3F2FD);
            }

            itemView.setOnClickListener(v -> {
                LocaleHelper.setLocale(this, code);
                // Recreate to apply immediately
                recreate();
            });

            container.addView(itemView);
        }
    }
}
