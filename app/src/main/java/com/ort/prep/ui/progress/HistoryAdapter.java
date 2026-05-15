package com.ort.prep.ui.progress;

import android.graphics.Color;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ort.prep.R;
import com.ort.prep.database.entities.TestResult;

import java.text.SimpleDateFormat;
import java.util.*;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final List<TestResult> allItems;        // полный список (оригинал)
    private final List<TestResult> filteredItems;   // отображаемый список после фильтра
    private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd.MM.yyyy  HH:mm", Locale.getDefault());

    // Активные фильтры
    private long filterFrom = 0;   // 0 = не задан
    private long filterTo   = 0;   // 0 = не задан
    private String filterSubject = null; // null = все предметы

    public HistoryAdapter(List<TestResult> list) {
        this.allItems      = new ArrayList<>(list);
        this.filteredItems = new ArrayList<>(list);
    }

    // ─────────────────── фильтрация ───────────────────

    /** Фильтр по диапазону дат (передай 0 чтобы сбросить границу) */
    public void filterByDateRange(long fromMs, long toMs) {
        this.filterFrom   = fromMs;
        this.filterTo     = toMs;
        applyFilters();
    }

    /** Фильтр по предмету (null = все) */
    public void filterBySubject(String subjectId) {
        this.filterSubject = subjectId;
        applyFilters();
    }

    /** Сбросить все фильтры */
    public void clearFilters() {
        this.filterFrom    = 0;
        this.filterTo      = 0;
        this.filterSubject = null;
        applyFilters();
    }

    private void applyFilters() {
        filteredItems.clear();
        for (TestResult r : allItems) {
            if (filterFrom > 0 && r.dateTime < filterFrom) continue;
            if (filterTo   > 0 && r.dateTime > filterTo)   continue;
            if (filterSubject != null && !filterSubject.isEmpty()
                    && !r.subjectId.equals(filterSubject))  continue;
            filteredItems.add(r);
        }
        notifyDataSetChanged();
    }

    /** Обновить весь список (новые данные из БД) */
    public void updateData(List<TestResult> newList) {
        allItems.clear();
        allItems.addAll(newList);
        applyFilters();
    }

    public int getFilteredCount() { return filteredItems.size(); }
    public int getTotalCount()    { return allItems.size(); }

    // ─────────────────── RecyclerView ───────────────────

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TestResult r = filteredItems.get(position);

        holder.tvSubject.setText(r.subjectName);
        holder.tvDate.setText(sdf.format(new Date(r.dateTime)));
        holder.tvScore.setText(Math.round(r.scorePercent) + "%"
                + "  (" + r.correctAnswers + "/" + r.totalQuestions + ")");

        // Цвет результата
        int color;
        if      (r.scorePercent >= 80) color = Color.parseColor("#2E7D32");
        else if (r.scorePercent >= 60) color = Color.parseColor("#F57F17");
        else                           color = Color.parseColor("#C62828");
        holder.tvScore.setTextColor(color);

        // Полоска-индикатор слева
        holder.viewStripe.setBackgroundColor(color);
    }

    @Override
    public int getItemCount() { return filteredItems.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvDate, tvScore;
        View     viewStripe;

        ViewHolder(View v) {
            super(v);
            tvSubject  = v.findViewById(R.id.tvSubject);
            tvDate     = v.findViewById(R.id.tvDate);
            tvScore    = v.findViewById(R.id.tvScore);
            viewStripe = v.findViewById(R.id.viewStripe);
        }
    }
}