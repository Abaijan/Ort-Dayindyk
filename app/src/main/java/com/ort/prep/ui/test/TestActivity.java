package com.ort.prep.ui.test;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.ort.prep.R;
import com.ort.prep.database.entities.Question;
import com.ort.prep.ui.BaseActivity;
import com.ort.prep.ui.results.ResultActivity;
import com.ort.prep.utils.TestSession;

import java.util.*;

public class TestActivity extends BaseActivity {

    private TextView     tvProgress, tvQuestion, tvTimer, tvQuestionType;
    private ProgressBar  progressBarTop;
    private LinearLayout layoutTimer;
    private Button       btnNext;
    private TestSession  session;
    private CountDownTimer countDownTimer;
    private boolean answered = false;

    // TYPE_SINGLE
    private LinearLayout layoutSingle;
    private Button btnA, btnB, btnC, btnD;

    // TYPE_MULTIPLE
    private LinearLayout layoutMultiple;
    private CheckBox     cbA, cbB, cbC, cbD;
    private TextView     tvMultiHint;

    // TYPE_INPUT
    private LinearLayout layoutInput;
    private EditText     etAnswer;
    private Button       btnCheckInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);
        session = TestSession.getInstance();

        tvProgress     = findViewById(R.id.tvProgress);
        tvQuestion     = findViewById(R.id.tvQuestion);
        tvTimer        = findViewById(R.id.tvTimer);
        tvQuestionType = findViewById(R.id.tvQuestionType);
        layoutTimer    = findViewById(R.id.layoutTimer);
        progressBarTop = findViewById(R.id.progressBar);
        btnNext        = findViewById(R.id.btnNext);

        layoutSingle   = findViewById(R.id.layoutSingle);
        btnA = findViewById(R.id.btnA); btnB = findViewById(R.id.btnB);
        btnC = findViewById(R.id.btnC); btnD = findViewById(R.id.btnD);

        layoutMultiple = findViewById(R.id.layoutMultiple);
        cbA = findViewById(R.id.cbA); cbB = findViewById(R.id.cbB);
        cbC = findViewById(R.id.cbC); cbD = findViewById(R.id.cbD);
        tvMultiHint    = findViewById(R.id.tvMultiHint);

        layoutInput    = findViewById(R.id.layoutInput);
        etAnswer       = findViewById(R.id.etAnswer);
        btnCheckInput  = findViewById(R.id.btnCheckInput);

        View.OnClickListener singleCl = v -> {
            if (answered) return;
            int idx = v==btnA?0 : v==btnB?1 : v==btnC?2 : 3;
            selectSingleAnswer(idx);
        };
        btnA.setOnClickListener(singleCl); btnB.setOnClickListener(singleCl);
        btnC.setOnClickListener(singleCl); btnD.setOnClickListener(singleCl);

        btnCheckInput.setOnClickListener(v -> checkInputAnswer());
        etAnswer.setOnEditorActionListener((v, id, e) -> {
            if (id == EditorInfo.IME_ACTION_DONE) { checkInputAnswer(); return true; }
            return false;
        });

        btnNext.setOnClickListener(v -> {
            Question q = session.getCurrentQuestion();
            if (q == null) return;
            if (q.questionType == Question.TYPE_MULTIPLE && !answered) {
                confirmMultiAnswer(); return;
            }
            if (!answered) {
                Toast.makeText(this, "Выберите ответ", Toast.LENGTH_SHORT).show(); return;
            }
            goNext();
        });

        showCurrentQuestion();
    }

    private void showCurrentQuestion() {
        Question q = session.getCurrentQuestion();
        if (q == null) { finishTest(); return; }
        answered = false;
        btnNext.setText("Далее →");
        btnNext.setVisibility(View.GONE);

        int cur = session.currentIndex + 1, tot = session.questions.size();
        tvProgress.setText(cur + " / " + tot);
        progressBarTop.setMax(tot); progressBarTop.setProgress(cur);
        tvQuestion.setText(q.questionText);

        layoutSingle.setVisibility(View.GONE);
        layoutMultiple.setVisibility(View.GONE);
        layoutInput.setVisibility(View.GONE);

        switch (q.questionType) {
            case Question.TYPE_SINGLE:
                tvQuestionType.setText("Один правильный ответ");
                tvQuestionType.setBackgroundColor(Color.parseColor("#E3F2FD"));
                tvQuestionType.setTextColor(Color.parseColor("#1565C0"));
                showSingleLayout(q); break;
            case Question.TYPE_MULTIPLE:
                tvQuestionType.setText("Несколько правильных ответов");
                tvQuestionType.setBackgroundColor(Color.parseColor("#F3E5F5"));
                tvQuestionType.setTextColor(Color.parseColor("#6A1B9A"));
                showMultipleLayout(q); break;
            case Question.TYPE_INPUT:
                tvQuestionType.setText("Введите ответ");
                tvQuestionType.setBackgroundColor(Color.parseColor("#E8F5E9"));
                tvQuestionType.setTextColor(Color.parseColor("#2E7D32"));
                showInputLayout(); break;
        }

        if (session.timerEnabled) {
            startTimer(session.timeLimitSeconds);
            layoutTimer.setVisibility(View.VISIBLE);
        } else { layoutTimer.setVisibility(View.GONE); }
    }

    // ── SINGLE ──
    private void showSingleLayout(Question q) {
        layoutSingle.setVisibility(View.VISIBLE);
        resetSingleButtons();
        btnA.setText("A)  " + q.optionA); btnB.setText("B)  " + q.optionB);
        btnC.setText("C)  " + q.optionC); btnD.setText("D)  " + q.optionD);
    }

    private void selectSingleAnswer(int idx) {
        answered = true;
        session.answerSingle(idx);
        if (countDownTimer != null) countDownTimer.cancel();
        Question q = session.getCurrentQuestion();
        Button[] btns = {btnA, btnB, btnC, btnD};
        for (int i = 0; i < 4; i++) {
            if (i == q.correctAnswer) colorBtn(btns[i], true);
            else if (i == idx) colorBtn(btns[i], false);
        }
        btnNext.setVisibility(View.VISIBLE);
    }

    private void resetSingleButtons() {
        for (Button b : new Button[]{btnA,btnB,btnC,btnD}) {
            b.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.bg_surface));
            b.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        }
    }

    private void colorBtn(Button btn, boolean correct) {
        btn.setBackgroundTintList(ContextCompat.getColorStateList(this,
                correct ? R.color.correct_green : R.color.wrong_red));
        btn.setTextColor(Color.WHITE);
    }

    // ── MULTIPLE ──
    private void showMultipleLayout(Question q) {
        layoutMultiple.setVisibility(View.VISIBLE);
        for (CheckBox cb : new CheckBox[]{cbA,cbB,cbC,cbD}) {
            cb.setChecked(false); cb.setEnabled(true);
            cb.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            cb.setBackgroundColor(Color.TRANSPARENT);
        }
        cbA.setText("A)  "+q.optionA); cbB.setText("B)  "+q.optionB);
        cbC.setText("C)  "+q.optionC); cbD.setText("D)  "+q.optionD);
        tvMultiHint.setText("Выберите все правильные варианты");
        tvMultiHint.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        btnNext.setVisibility(View.VISIBLE);
        btnNext.setText("Подтвердить");
    }

    private void confirmMultiAnswer() {
        answered = true;
        if (countDownTimer != null) countDownTimer.cancel();
        Set<Integer> sel = new HashSet<>();
        if (cbA.isChecked()) sel.add(0); if (cbB.isChecked()) sel.add(1);
        if (cbC.isChecked()) sel.add(2); if (cbD.isChecked()) sel.add(3);
        session.answerMulti(sel);
        for (CheckBox cb : new CheckBox[]{cbA,cbB,cbC,cbD}) cb.setEnabled(false);
        Question q = session.getCurrentQuestion();
        Set<Integer> correct = q.getCorrectAnswerSet();
        CheckBox[] cbs = {cbA,cbB,cbC,cbD};
        for (int i = 0; i < 4; i++) {
            if (correct.contains(i)) {
                cbs[i].setTextColor(ContextCompat.getColor(this, R.color.correct_green));
                cbs[i].setBackgroundColor(Color.parseColor("#E8F5E9"));
            } else if (sel.contains(i)) {
                cbs[i].setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
                cbs[i].setBackgroundColor(Color.parseColor("#FFEBEE"));
            }
        }
        boolean ok = sel.equals(correct);
        tvMultiHint.setText(ok ? "✅ Верно!" : "❌ Не все верно. Правильные — зелёные.");
        tvMultiHint.setTextColor(ContextCompat.getColor(this, ok ? R.color.correct_green : R.color.wrong_red));
        btnNext.setText("Далее →");
    }

    // ── INPUT ──
    private void showInputLayout() {
        layoutInput.setVisibility(View.VISIBLE);
        etAnswer.setText(""); etAnswer.setEnabled(true);
        etAnswer.setHint("Введите ответ...");
        etAnswer.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        etAnswer.setBackgroundColor(Color.TRANSPARENT);
        btnCheckInput.setEnabled(true); btnCheckInput.setText("Проверить");
        etAnswer.requestFocus();
    }

    private void checkInputAnswer() {
        String input = etAnswer.getText().toString().trim();
        if (input.isEmpty()) { Toast.makeText(this,"Введите ответ",Toast.LENGTH_SHORT).show(); return; }
        answered = true;
        session.answerText(input);
        if (countDownTimer != null) countDownTimer.cancel();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etAnswer.getWindowToken(), 0);
        etAnswer.setEnabled(false); btnCheckInput.setEnabled(false);
        Question q = session.getCurrentQuestion();
        boolean ok = q.checkInputAnswer(input);
        if (ok) {
            etAnswer.setBackgroundColor(Color.parseColor("#E8F5E9"));
            etAnswer.setTextColor(ContextCompat.getColor(this, R.color.correct_green));
            btnCheckInput.setText("✅ Верно!");
        } else {
            etAnswer.setBackgroundColor(Color.parseColor("#FFEBEE"));
            etAnswer.setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
            btnCheckInput.setText("❌ Правильно: " + q.correctInputAnswer);
        }
        btnNext.setVisibility(View.VISIBLE); btnNext.setText("Далее →");
    }

    // ── TIMER / NAV ──
    private void startTimer(int seconds) {
        if (countDownTimer != null) countDownTimer.cancel();
        tvTimer.setText(fmt(seconds));
        countDownTimer = new CountDownTimer(seconds * 1000L, 1000) {
            @Override public void onTick(long ms) {
                int s = (int)(ms/1000); tvTimer.setText(fmt(s));
                tvTimer.setTextColor(ContextCompat.getColor(TestActivity.this,
                        s<=10 ? R.color.wrong_red : R.color.text_primary));
            }
            @Override public void onFinish() {
                Toast.makeText(TestActivity.this,"Время вышло!",Toast.LENGTH_SHORT).show();
                answered = true; btnNext.setVisibility(View.VISIBLE); btnNext.setText("Далее →");
            }
        }.start();
    }

    private String fmt(int s) { return String.format(Locale.getDefault(),"%02d:%02d",s/60,s%60); }

    private void goNext() {
        btnNext.setText("Далее →");
        session.next();
        if (session.isFinished()) finishTest(); else showCurrentQuestion();
    }

    private void finishTest() {
        if (countDownTimer != null) countDownTimer.cancel();
        startActivity(new Intent(this, ResultActivity.class)); finish();
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Выйти из теста?").setMessage("Прогресс будет потерян.")
                .setPositiveButton("Выйти",(d,w)->{if(countDownTimer!=null)countDownTimer.cancel();finish();})
                .setNegativeButton("Продолжить",null).show();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}