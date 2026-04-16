package com.example.quizapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class QuizActivity extends AppCompatActivity {

    // --- question bank ---
    private final String[][] options = {
            {"Sydney", "Melbourne", "Canberra", "Brisbane"},
            {"Venus", "Mars", "Jupiter", "Saturn"},
            {"132", "144", "124", "148"},
            {"Charles Dickens", "Jane Austen", "William Shakespeare", "Mark Twain"},
            {"WO", "H2O", "HO2", "OW"},
            {"USA", "Russia", "India", "China"},
            {"150,000", "200,000", "300,000", "350,000"},
            {"1942", "1943", "1944", "1945"},
            {"Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen"},
            {"5", "6", "7", "8"}
    };

    private final String[] questions = {
            "What is the capital of Australia?",
            "Which planet is known as the Red Planet?",
            "What is 12 × 12?",
            "Who wrote 'Romeo and Juliet'?",
            "What is the chemical symbol for water?",
            "Which country has the largest population?",
            "Approximate speed of light in km/s?",
            "In which year did World War II end?",
            "Which gas do plants absorb during photosynthesis?",
            "How many continents are there on Earth?"
    };

    private final int[] answers = {2, 1, 1, 2, 1, 3, 2, 3, 2, 2};

    // --- state ---
    private int currentIndex = 0;
    private int score = 0;
    private boolean answered = false;

    // --- views ---
    private TextView tvQuestion, tvProgress;
    private ProgressBar progressBar;
    private RadioGroup radioGroup;
    private RadioButton[] radioButtons = new RadioButton[4];
    private Button btnSubmit, btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(
                isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.quizRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvQuestion  = findViewById(R.id.tvQuestion);
        tvProgress  = findViewById(R.id.tvProgress);
        progressBar = findViewById(R.id.progressBar);
        radioGroup  = findViewById(R.id.radioGroup);
        btnSubmit   = findViewById(R.id.btnSubmit);
        btnNext     = findViewById(R.id.btnNext);

        radioButtons[0] = findViewById(R.id.rbOption1);
        radioButtons[1] = findViewById(R.id.rbOption2);
        radioButtons[2] = findViewById(R.id.rbOption3);
        radioButtons[3] = findViewById(R.id.rbOption4);

        Switch switchTheme = findViewById(R.id.switchTheme);
        switchTheme.setChecked(isDark);
        switchTheme.setOnCheckedChangeListener((btn, checked) -> {
            prefs.edit().putBoolean("dark_mode", checked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        progressBar.setMax(questions.length);
        loadQuestion();

        btnSubmit.setOnClickListener(v -> {
            if (answered) return;

            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Pick an answer first!", Toast.LENGTH_SHORT).show();
                return;
            }

            answered = true;

            // figure out which index was selected
            int selectedIndex = -1;
            for (int i = 0; i < 4; i++) {
                if (radioButtons[i].getId() == selectedId) {
                    selectedIndex = i;
                    break;
                }
            }

            int correct = answers[currentIndex];

            // lock all options so user can't change answer
            for (RadioButton rb : radioButtons) rb.setEnabled(false);

            if (selectedIndex == correct) {
                score++;
                radioButtons[selectedIndex].setBackgroundColor(
                        ContextCompat.getColor(this, R.color.correct_green));
            } else {
                radioButtons[selectedIndex].setBackgroundColor(
                        ContextCompat.getColor(this, R.color.wrong_red));
                radioButtons[correct].setBackgroundColor(
                        ContextCompat.getColor(this, R.color.correct_green));
            }

            btnSubmit.setEnabled(false);
            btnNext.setEnabled(true);
        });

        btnNext.setOnClickListener(v -> {
            currentIndex++;
            if (currentIndex >= questions.length) {
                // quiz done, go to results
                String userName = getIntent().getStringExtra("user_name");
                Intent intent = new Intent(this, ResultsActivity.class);
                intent.putExtra("score", score);
                intent.putExtra("total", questions.length);
                intent.putExtra("user_name", userName);
                startActivity(intent);
                finish();
            } else {
                loadQuestion();
            }
        });
    }

    private void loadQuestion() {
        answered = false;
        btnSubmit.setEnabled(true);
        btnNext.setEnabled(false);

        radioGroup.clearCheck();
        for (RadioButton rb : radioButtons) {
            rb.setEnabled(true);
            rb.setBackgroundColor(Color.TRANSPARENT);
        }

        tvQuestion.setText(questions[currentIndex]);

        for (int i = 0; i < 4; i++) {
            radioButtons[i].setText(options[currentIndex][i]);
        }

        // progress bar shows how many are done (not including current)
        progressBar.setProgress(currentIndex);
        tvProgress.setText("Question " + (currentIndex + 1) + " of " + questions.length
                + "  (" + currentIndex + "/" + questions.length + " done)");
    }
}