package com.example.quizapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(
                isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_results);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.resultsRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int score   = getIntent().getIntExtra("score", 0);
        int total   = getIntent().getIntExtra("total", 10);
        String name = getIntent().getStringExtra("user_name");
        if (name == null) name = "Student";

        TextView tvName    = findViewById(R.id.tvResultName);
        TextView tvScore   = findViewById(R.id.tvScore);
        TextView tvMessage = findViewById(R.id.tvMessage);
        Button btnNewQuiz  = findViewById(R.id.btnNewQuiz);
        Button btnFinish   = findViewById(R.id.btnFinish);
        Switch switchTheme = findViewById(R.id.switchTheme);

        tvName.setText("Well done, " + name + "!");
        tvScore.setText(score + " / " + total);

        int pct = (int) ((score / (float) total) * 100);
        if      (pct == 100) tvMessage.setText("Perfect score! Absolutely nailed it 🎉");
        else if (pct >= 80)  tvMessage.setText("Great job! You really know your stuff.");
        else if (pct >= 60)  tvMessage.setText("Not bad at all! A bit more revision and you'll ace it.");
        else if (pct >= 40)  tvMessage.setText("Keep at it — practice makes perfect!");
        else                 tvMessage.setText("Tough one! Give it another shot.");

        switchTheme.setChecked(isDark);
        switchTheme.setOnCheckedChangeListener((btn, checked) -> {
            prefs.edit().putBoolean("dark_mode", checked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // name is already saved in SharedPrefs, MainActivity will restore it automatically
        btnNewQuiz.setOnClickListener(v -> finish());

        btnFinish.setOnClickListener(v -> finishAffinity());
    }
}