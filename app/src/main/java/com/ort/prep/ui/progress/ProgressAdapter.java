package com.ort.prep.ui.progress;

import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ort.prep.database.entities.UserProgress;
import com.ort.prep.R;

import java.util.List;

public class ProgressAdapter extends RecyclerView.Adapter<ProgressAdapter.ViewHolder> {

    private final List<UserProgress> list;

    public ProgressAdapter(List<UserProgress> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_progress, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserProgress p = list.get(position);
        holder.tvSubject.setText(p.subjectName);
        holder.tvTopic.setText(p.topicName);
        holder.tvMastery.setText(Math.round(p.masteryPercent) + "%");
        holder.tvAttempts.setText(p.correctAttempts + "/" + p.totalAttempts + " верно");
        holder.progressBar.setProgress(Math.round(p.masteryPercent));

        int color;
        if (p.masteryPercent >= 80) color = Color.parseColor("#4CAF50");
        else if (p.masteryPercent >= 60) color = Color.parseColor("#FF9800");
        else color = Color.parseColor("#F44336");

        holder.tvMastery.setTextColor(color);
        holder.progressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(color));

        // Метка "слабая тема"
        if (p.isWeak()) {
            holder.tvWeak.setVisibility(View.VISIBLE);
        } else {
            holder.tvWeak.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvTopic, tvMastery, tvAttempts, tvWeak;
        ProgressBar progressBar;

        ViewHolder(View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvTopic = itemView.findViewById(R.id.tvTopic);
            tvMastery = itemView.findViewById(R.id.tvMastery);
            tvAttempts = itemView.findViewById(R.id.tvAttempts);
            tvWeak = itemView.findViewById(R.id.tvWeak);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}
