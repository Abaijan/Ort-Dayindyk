package com.ort.prep.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.ort.prep.R;
import com.ort.prep.ui.auth.LoginActivity;
import com.ort.prep.utils.LocaleHelper;
import com.ort.prep.utils.PrefsManager;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        PrefsManager prefs = new PrefsManager(requireContext());

        TextView     tvName    = view.findViewById(R.id.tvProfileName);
        TextView     tvEmail   = view.findViewById(R.id.tvProfileEmail);
        TextView     tvCurLang = view.findViewById(R.id.tvCurrentLanguage);
        Button       btnLogout = view.findViewById(R.id.btnLogout);
        LinearLayout rowLang   = view.findViewById(R.id.rowLanguage);  // ← LinearLayout, не View

        tvName.setText(prefs.getUserName());
        tvEmail.setText(prefs.getUserEmail());

        // Показываем текущий язык
        tvCurLang.setText(LocaleHelper.getLanguageDisplayName(
                LocaleHelper.getCurrentLanguage(requireContext())));

        // Клик по строке языка → открываем экран выбора
        rowLang.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LanguageActivity.class)));

        // Выход
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            prefs.logout();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Обновляем лейбл языка при возврате с экрана выбора
        View root = getView();
        if (root != null) {
            TextView tvCurLang = root.findViewById(R.id.tvCurrentLanguage);
            if (tvCurLang != null) {
                tvCurLang.setText(LocaleHelper.getLanguageDisplayName(
                        LocaleHelper.getCurrentLanguage(requireContext())));
            }
        }
    }
}