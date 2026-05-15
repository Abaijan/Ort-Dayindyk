package com.ort.prep.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.ort.prep.R;
import com.ort.prep.ui.test.SubjectSelectActivity;
import com.ort.prep.utils.PrefsManager;

public class HomeFragment extends Fragment {

    private HomeViewModel viewModel;
    private PrefsManager prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = new PrefsManager(requireContext());
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        TextView tvWelcome = view.findViewById(R.id.tvWelcome);
        TextView tvStats = view.findViewById(R.id.tvStats);
        Button btnStartTest = view.findViewById(R.id.btnStartTest);
        Button btnSmartTest = view.findViewById(R.id.btnSmartTest);
        TextView tvLastResult = view.findViewById(R.id.tvLastResult);

        tvWelcome.setText("Привет, " + prefs.getUserName() + "!");

        btnStartTest.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), SubjectSelectActivity.class));
        });

        btnSmartTest.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), SubjectSelectActivity.class);
            intent.putExtra("smart_mode", true);
            startActivity(intent);
        });

        // Наблюдаем за статистикой
        viewModel.getTotalTests().observe(getViewLifecycleOwner(), count -> {
            tvStats.setText("Пройдено тестов: " + count);
        });

        viewModel.getLastResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                tvLastResult.setText(String.format("Последний тест: %s — %.0f%%",
                        result.subjectName, result.scorePercent));
                tvLastResult.setVisibility(View.VISIBLE);
            } else {
                tvLastResult.setVisibility(View.GONE);
            }
        });
    }
}
