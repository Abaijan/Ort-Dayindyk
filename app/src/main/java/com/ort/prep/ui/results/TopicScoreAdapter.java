package com.ort.prep.ui.results;

import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.ort.prep.R;
import java.util.*;

public class TopicScoreAdapter extends RecyclerView.Adapter<TopicScoreAdapter.ViewHolder> {

    private final List<Map.Entry<String, Float>> entries;
    private final Map<String, String> topicNames;

    public TopicScoreAdapter(Map<String, Float> scores, Map<String, String> names) {
        this.entries = new ArrayList<>(scores.entrySet());
        this.topicNames = names;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_topic_score, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map.Entry<String, Float> entry = entries.get(position);
        String topicId = entry.getKey();
        float score = entry.getValue();
        String name = topicNames.getOrDefault(topicId, topicId);

        holder.tvTopicName.setText(name);
        holder.tvPercent.setText(Math.round(score) + "%");
        holder.progressBar.setProgress(Math.round(score));

        int color;
        if (score >= 80) color = ContextCompat.getColor(holder.itemView.getContext(), R.color.correct_green);
        else if (score >= 60) color = Color.parseColor("#FF9800");
        else color = ContextCompat.getColor(holder.itemView.getContext(), R.color.wrong_red);

        holder.tvPercent.setTextColor(color);
        holder.progressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(color));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTopicName, tvPercent;
        ProgressBar progressBar;

        ViewHolder(View itemView) {
            super(itemView);
            tvTopicName = itemView.findViewById(R.id.tvTopicName);
            tvPercent = itemView.findViewById(R.id.tvPercent);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}
