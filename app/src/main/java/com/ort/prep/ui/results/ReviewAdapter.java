package com.ort.prep.ui.results;

import android.graphics.Color;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ort.prep.database.entities.Question;
import com.ort.prep.R;

import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final List<Question> questions;
    private final List<Integer> userAnswers;
    private static final String[] LABELS = {"A", "B", "C", "D"};

    public ReviewAdapter(List<Question> questions, List<Integer> userAnswers) {
        this.questions = questions;
        this.userAnswers = userAnswers;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Question q = questions.get(position);
        int userAns = position < userAnswers.size() ? userAnswers.get(position) : -1;
        boolean isCorrect = userAns == q.correctAnswer;

        holder.tvNumber.setText((position + 1) + ". " + q.topicName);
        holder.tvQuestion.setText(q.questionText);

        // Ответы
        String[] options = {q.optionA, q.optionB, q.optionC, q.optionD};
        StringBuilder answersText = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            String prefix = LABELS[i] + ") ";
            if (i == q.correctAnswer) {
                answersText.append("✅ ").append(prefix).append(options[i]).append("\n");
            } else if (i == userAns) {
                answersText.append("❌ ").append(prefix).append(options[i]).append("\n");
            } else {
                answersText.append("   ").append(prefix).append(options[i]).append("\n");
            }
        }
        holder.tvAnswers.setText(answersText.toString().trim());

        // Пояснение
        if (q.explanation != null && !q.explanation.isEmpty()) {
            holder.tvExplanation.setText("💡 " + q.explanation);
            holder.tvExplanation.setVisibility(View.VISIBLE);
        } else {
            holder.tvExplanation.setVisibility(View.GONE);
        }

        // Фон карточки
        int bgColor = isCorrect
                ? Color.parseColor("#F0FFF0")
                : Color.parseColor("#FFF0F0");
        holder.itemView.setBackgroundColor(bgColor);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvQuestion, tvAnswers, tvExplanation;

        ViewHolder(View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tvNumber);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            tvAnswers = itemView.findViewById(R.id.tvAnswers);
            tvExplanation = itemView.findViewById(R.id.tvExplanation);
        }
    }
}
