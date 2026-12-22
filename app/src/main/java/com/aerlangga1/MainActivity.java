package com.aerlangga1;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvInfo, tvTimer, tvQuestion, tvFeedback;
    private Button btnOptionA, btnOptionB, btnRestart;

    private CountDownTimer countDownTimer;
    private final Random random = new Random();

    private int score = 0;
    private int questionNumber = 0;
    private final int totalQuestions = 10; // Ubah sesuai kebutuhan
    private int correctAnswer = 0;
    private boolean isGameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Bangun UI secara programatik (tanpa XML)
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#F4F6F9"));
        int pad = dp(24);
        root.setPadding(pad, pad, pad, pad);

        // Baris atas: Skor & Soal ke-n
        tvInfo = new TextView(this);
        tvInfo.setTextSize(18f);
        tvInfo.setTextColor(Color.DKGRAY);
        tvInfo.setGravity(Gravity.CENTER);
        root.addView(tvInfo, matchWrap(0, 0, 0, dp(12)));

        // Timer 10 detik
        tvTimer = new TextView(this);
        tvTimer.setTextSize(22f);
        tvTimer.setTextColor(Color.parseColor("#D32F2F"));
        tvTimer.setGravity(Gravity.CENTER);
        root.addView(tvTimer, matchWrap(0, 0, 0, dp(24)));

        // Soal matematika
        tvQuestion = new TextView(this);
        tvQuestion.setTextSize(42f);
        tvQuestion.setTextColor(Color.parseColor("#1A237E"));
        tvQuestion.setGravity(Gravity.CENTER);
        root.addView(tvQuestion, matchWrap(0, dp(16), 0, dp(32)));

        // Container tombol A dan B
        LinearLayout optionsRow = new LinearLayout(this);
        optionsRow.setOrientation(LinearLayout.HORIZONTAL);
        optionsRow.setGravity(Gravity.CENTER);

        btnOptionA = createOptionButton("A");
        btnOptionB = createOptionButton("B");

        LinearLayout.LayoutParams btnParamsA = new LinearLayout.LayoutParams(0, dp(72), 1f);
        btnParamsA.setMarginEnd(dp(10));
        optionsRow.addView(btnOptionA, btnParamsA);

        LinearLayout.LayoutParams btnParamsB = new LinearLayout.LayoutParams(0, dp(72), 1f);
        btnParamsB.setMarginStart(dp(10));
        optionsRow.addView(btnOptionB, btnParamsB);

        root.addView(optionsRow, matchWrap(0, 0, 0, dp(24)));

        // Feedback jawaban
        tvFeedback = new TextView(this);
        tvFeedback.setTextSize(18f);
        tvFeedback.setGravity(Gravity.CENTER);
        root.addView(tvFeedback, matchWrap(0, 0, 0, dp(24)));

        // Tombol Main Lagi (muncul saat selesai)
        btnRestart = new Button(this);
        btnRestart.setText("Main Lagi");
        btnRestart.setTextSize(18f);
        btnRestart.setBackgroundColor(Color.parseColor("#2E7D32"));
        btnRestart.setTextColor(Color.WHITE);
        btnRestart.setVisibility(View.GONE);
        btnRestart.setOnClickListener(v -> startNewGame());
        root.addView(btnRestart, matchWrap(0, 0, 0, 0));

        setContentView(root);

        btnOptionA.setOnClickListener(v -> checkAnswer(btnOptionA));
        btnOptionB.setOnClickListener(v -> checkAnswer(btnOptionB));

        startNewGame();
    }

    private Button createOptionButton(String prefix) {
        Button btn = new Button(this);
        btn.setTag(prefix);
        btn.setTextSize(22f);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor("#1976D2"));
        return btn;
    }

    private void startNewGame() {
        score = 0;
        questionNumber = 0;
        isGameOver = false;
        tvFeedback.setText("");
        btnRestart.setVisibility(View.GONE);
        setOptionsEnabled(true);
        nextQuestion();
    }

    private void nextQuestion() {
        cancelTimer();

        if (questionNumber >= totalQuestions) {
            finishGame();
            return;
        }

        questionNumber++;
        boolean isAddition = random.nextBoolean();

        int a, b;
        if (isAddition) {
            a = random.nextInt(20) + 1;
            b = random.nextInt(20) + 1;
            correctAnswer = a + b;
            tvQuestion.setText(a + " + " + b + " = ?");
        } else {
            a = random.nextInt(20) + 5;
            b = random.nextInt(a) + 1; // agar hasil selalu >= 0
            correctAnswer = a - b;
            tvQuestion.setText(a + " - " + b + " = ?");
        }

        // Buat jawaban pengecoh (salah) yang tidak sama dengan jawaban benar
        int offset = random.nextInt(5) + 1;
        int wrongAnswer = random.nextBoolean() ? correctAnswer + offset : Math.max(0, correctAnswer - offset);
        if (wrongAnswer == correctAnswer) {
            wrongAnswer = correctAnswer + 2;
        }

        // Acak posisi A dan B
        boolean correctOnA = random.nextBoolean();
        int valueA = correctOnA ? correctAnswer : wrongAnswer;
        int valueB = correctOnA ? wrongAnswer : correctAnswer;

        btnOptionA.setText("A. " + valueA);
        btnOptionB.setText("B. " + valueB);

        updateInfo();
        setOptionsEnabled(true);
        startTimer();
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(10_000, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = (millisUntilFinished / 1000) + 1;
                if (seconds > 10) seconds = 10;
                tvTimer.setText("Waktu: " + seconds + " detik");
            }

            @Override
            public void onFinish() {
                if (isGameOver) return;
                setOptionsEnabled(false);
                tvTimer.setText("Waktu: 0 detik");
                tvFeedback.setText("Waktu habis! Jawaban: " + correctAnswer);
                tvFeedback.setTextColor(Color.parseColor("#E65100"));

                tvQuestion.postDelayed(() -> {
                    if (!isGameOver) nextQuestion();
                }, 1200);
            }
        }.start();
    }

    private void checkAnswer(Button clickedButton) {
        if (isGameOver) return;
        cancelTimer();
        setOptionsEnabled(false);

        int selectedValue = extractNumber(clickedButton.getText().toString());
        if (selectedValue == correctAnswer) {
            score += 10;
            tvFeedback.setText("Benar! +10");
            tvFeedback.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            tvFeedback.setText("Salah! Jawaban: " + correctAnswer);
            tvFeedback.setTextColor(Color.parseColor("#C62828"));
        }

        updateInfo();

        tvQuestion.postDelayed(() -> {
            if (!isGameOver) nextQuestion();
        }, 1000);
    }

    private int extractNumber(String text) {
        int dotIndex = text.indexOf('.');
        String numPart = (dotIndex != -1) ? text.substring(dotIndex + 1).trim() : text.trim();
        return Integer.parseInt(numPart);
    }

    private void finishGame() {
        isGameOver = true;
        cancelTimer();
        setOptionsEnabled(false);
        tvTimer.setText("Selesai!");
        tvQuestion.setText("Skor Akhir: " + score);
        tvFeedback.setText("Mainkan lagi untuk mencoba skor lebih tinggi.");
        tvFeedback.setTextColor(Color.DKGRAY);
        btnRestart.setVisibility(View.VISIBLE);
    }

    private void updateInfo() {
        tvInfo.setText("Soal " + questionNumber + "/" + totalQuestions + "   |   Skor: " + score);
    }

    private void setOptionsEnabled(boolean enabled) {
        btnOptionA.setEnabled(enabled);
        btnOptionB.setEnabled(enabled);
        float alpha = enabled ? 1.0f : 0.6f;
        btnOptionA.setAlpha(alpha);
        btnOptionB.setAlpha(alpha);
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    private LinearLayout.LayoutParams matchWrap(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(left, top, right, bottom);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimer();
    }
}
