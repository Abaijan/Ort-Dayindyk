package com.ort.prep.ui.test;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ort.prep.R;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    public interface OnSubjectClick {
        void onClick(String subjectId, String subjectName);
    }

    private final String[][] subjects;
    private final OnSubjectClick listener;

    public SubjectAdapter(String[][] subjects, OnSubjectClick listener) {
        this.subjects = subjects;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] subject = subjects[position];
        holder.tvEmoji.setText(subject[2]);
        holder.tvName.setText(subject[1]);
        holder.itemView.setOnClickListener(v -> listener.onClick(subject[0], subject[1]));
    }

    @Override
    public int getItemCount() {
        return subjects.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName;

        ViewHolder(View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvName = itemView.findViewById(R.id.tvSubjectName);
        }
    }
}
