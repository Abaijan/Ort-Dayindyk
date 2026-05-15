package com.ort.prep.ui.progress;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ort.prep.R;
import com.ort.prep.database.entities.TestResult;
import com.ort.prep.database.entities.UserProgress;

import java.text.SimpleDateFormat;
import java.util.*;

public class ProgressFragment extends Fragment {

    private ProgressViewModel viewModel;
    private HistoryAdapter    historyAdapter;

    // Фильтр
    private long   filterFrom    = 0;
    private long   filterTo      = 0;
    private String filterSubject = null;

    // Для отображения выбранной даты
    private final SimpleDateFormat sdfDisplay =
            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    // UI элементы фильтра
    private TextView tvDateFrom, tvDateTo, tvFilterCount;
    private Button   btnClearFilter;
    private Spinner  spinnerSubject;
    private LinearLayout layoutFilterActive;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ProgressViewModel.class);

        // ── RecyclerViews ──
        RecyclerView rvProgress = view.findViewById(R.id.rvProgress);
        RecyclerView rvHistory  = view.findViewById(R.id.rvHistory);
        TextView     tvNoData   = view.findViewById(R.id.tvNoData);
        TextView     tvNoHistory = view.findViewById(R.id.tvNoHistory);
        BarChartView barChart   = view.findViewById(R.id.barChart);

        rvProgress.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHistory .setLayoutManager(new LinearLayoutManager(requireContext()));

        // ── Фильтры ──
        tvDateFrom       = view.findViewById(R.id.tvDateFrom);
        tvDateTo         = view.findViewById(R.id.tvDateTo);
        tvFilterCount    = view.findViewById(R.id.tvFilterCount);
        btnClearFilter   = view.findViewById(R.id.btnClearFilter);
        spinnerSubject   = view.findViewById(R.id.spinnerSubject);
        layoutFilterActive = view.findViewById(R.id.layoutFilterActive);

        // Кнопка "От"
        view.findViewById(R.id.btnDateFrom).setOnClickListener(v -> pickDate(true));

        // Кнопка "До"
        view.findViewById(R.id.btnDateTo).setOnClickListener(v -> pickDate(false));

        // Сброс фильтров
        btnClearFilter.setOnClickListener(v -> clearAllFilters());

        // ── Прогресс по темам ──
        viewModel.getAllProgress().observe(getViewLifecycleOwner(), progressList -> {
            if (progressList == null || progressList.isEmpty()) {
                tvNoData.setVisibility(View.VISIBLE);
                rvProgress.setVisibility(View.GONE);
                barChart.setVisibility(View.GONE);
            } else {
                tvNoData.setVisibility(View.GONE);
                rvProgress.setVisibility(View.VISIBLE);
                barChart.setVisibility(View.VISIBLE);
                rvProgress.setAdapter(new ProgressAdapter(progressList));

                // График
                List<BarChartView.BarEntry> chartEntries = new ArrayList<>();
                for (int i = 0; i < Math.min(progressList.size(), 8); i++) {
                    UserProgress p = progressList.get(i);
                    chartEntries.add(new BarChartView.BarEntry(p.topicName, p.masteryPercent));
                }
                barChart.setEntries(chartEntries);
            }
        });

        // ── История тестов ──
        viewModel.getRecentResults().observe(getViewLifecycleOwner(), results -> {
            if (results == null || results.isEmpty()) {
                tvNoHistory.setVisibility(View.VISIBLE);
                rvHistory.setVisibility(View.GONE);
                layoutFilterActive.setVisibility(View.GONE);
                return;
            }

            tvNoHistory.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);

            // Spinner предметов
            setupSubjectSpinner(results);

            if (historyAdapter == null) {
                historyAdapter = new HistoryAdapter(results);
                rvHistory.setAdapter(historyAdapter);
            } else {
                historyAdapter.updateData(results);
            }

            applyCurrentFilter();
        });
    }

    // ─────────── DatePicker ───────────

    private void pickDate(boolean isFrom) {
        Calendar cal = Calendar.getInstance();

        // Предзаполняем текущим значением если задано
        if (isFrom && filterFrom > 0) cal.setTimeInMillis(filterFrom);
        if (!isFrom && filterTo  > 0) cal.setTimeInMillis(filterTo);

        DatePickerDialog dlg = new DatePickerDialog(
                requireContext(),
                (dp, year, month, day) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, day);

                    if (isFrom) {
                        // Начало дня
                        selected.set(Calendar.HOUR_OF_DAY, 0);
                        selected.set(Calendar.MINUTE, 0);
                        selected.set(Calendar.SECOND, 0);
                        selected.set(Calendar.MILLISECOND, 0);
                        filterFrom = selected.getTimeInMillis();
                        tvDateFrom.setText(sdfDisplay.format(selected.getTime()));
                    } else {
                        // Конец дня
                        selected.set(Calendar.HOUR_OF_DAY, 23);
                        selected.set(Calendar.MINUTE, 59);
                        selected.set(Calendar.SECOND, 59);
                        selected.set(Calendar.MILLISECOND, 999);
                        filterTo = selected.getTimeInMillis();
                        tvDateTo.setText(sdfDisplay.format(selected.getTime()));
                    }
                    applyCurrentFilter();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        // Ограничиваем: "от" не может быть позже "до" и наоборот
        if (isFrom && filterTo > 0)   dlg.getDatePicker().setMaxDate(filterTo);
        if (!isFrom && filterFrom > 0) dlg.getDatePicker().setMinDate(filterFrom);
        // Нельзя выбрать будущее
        dlg.getDatePicker().setMaxDate(System.currentTimeMillis());

        dlg.show();
    }

    // ─────────── Spinner предметов ───────────

    private void setupSubjectSpinner(List<TestResult> results) {
        // Собираем уникальные предметы
        LinkedHashMap<String, String> subjectMap = new LinkedHashMap<>();
        subjectMap.put("", "Все предметы");
        for (TestResult r : results) {
            subjectMap.put(r.subjectId, r.subjectName);
        }

        List<String> displayNames = new ArrayList<>(subjectMap.values());
        List<String> ids          = new ArrayList<>(subjectMap.keySet());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                displayNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubject.setAdapter(adapter);

        // Восстанавливаем выбор если был
        if (filterSubject != null) {
            int idx = ids.indexOf(filterSubject);
            if (idx >= 0) spinnerSubject.setSelection(idx);
        }

        spinnerSubject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
                String selectedId = ids.get(pos);
                filterSubject = selectedId.isEmpty() ? null : selectedId;
                applyCurrentFilter();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // ─────────── Применить фильтр ───────────

    private void applyCurrentFilter() {
        if (historyAdapter == null) return;

        historyAdapter.filterByDateRange(filterFrom, filterTo);
        if (filterSubject != null) {
            historyAdapter.filterBySubject(filterSubject);
        }

        // Показываем панель «активный фильтр»
        boolean hasFilter = filterFrom > 0 || filterTo > 0 || filterSubject != null;
        layoutFilterActive.setVisibility(hasFilter ? View.VISIBLE : View.GONE);

        if (hasFilter) {
            int shown = historyAdapter.getFilteredCount();
            int total = historyAdapter.getTotalCount();
            tvFilterCount.setText("Показано: " + shown + " из " + total);
        }
    }

    private void clearAllFilters() {
        filterFrom    = 0;
        filterTo      = 0;
        filterSubject = null;

        tvDateFrom.setText("От");
        tvDateTo  .setText("До");

        if (spinnerSubject.getAdapter() != null) spinnerSubject.setSelection(0);

        if (historyAdapter != null) historyAdapter.clearFilters();
        layoutFilterActive.setVisibility(View.GONE);
    }
}