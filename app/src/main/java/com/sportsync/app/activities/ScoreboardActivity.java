package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import java.util.HashMap;
import java.util.Map;

public class ScoreboardActivity extends AppCompatActivity {

    private TextView tvScoreTeamA, tvScoreTeamB;
    private FirebaseFirestore db;
    private String matchId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scoreboard);

        tvScoreTeamA = findViewById(R.id.tvScoreTeamA);
        tvScoreTeamB = findViewById(R.id.tvScoreTeamB);
        db = FirebaseFirestore.getInstance();

        matchId = getIntent().getStringExtra("MATCH_ID");

        if (matchId == null) {
            Toast.makeText(this, "Error loading scoreboard", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeScoreboard();
        listenForScoreUpdates();

        findViewById(R.id.btnAddTeamA).setOnClickListener(v -> updateScore("teamA"));
        findViewById(R.id.btnAddTeamB).setOnClickListener(v -> updateScore("teamB"));
        findViewById(R.id.btnEndMatch).setOnClickListener(v -> finish());
    }

    private void initializeScoreboard() {
        // Create the scoreboard document if it doesn't exist yet
        db.collection("scoreboards").document(matchId).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) {
                Map<String, Object> initialScore = new HashMap<>();
                initialScore.put("teamA", 0);
                initialScore.put("teamB", 0);
                db.collection("scoreboards").document(matchId).set(initialScore);
            }
        });
    }

    private void listenForScoreUpdates() {
        // Real-time listener: instantly updates the UI when the database changes
        db.collection("scoreboards").document(matchId).addSnapshotListener((value, error) -> {
            if (error != null || value == null || !value.exists()) return;

            Long scoreA = value.getLong("teamA");
            Long scoreB = value.getLong("teamB");

            if (scoreA != null) tvScoreTeamA.setText(String.valueOf(scoreA));
            if (scoreB != null) tvScoreTeamB.setText(String.valueOf(scoreB));
        });
    }

    private void updateScore(String team) {
        // Increment the score in the database securely
        db.collection("scoreboards").document(matchId)
                .update(team, com.google.firebase.firestore.FieldValue.increment(1))
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to update score", Toast.LENGTH_SHORT).show());
    }
}