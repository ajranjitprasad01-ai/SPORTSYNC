package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.Team;

public class TeamDetailsActivity extends AppCompatActivity {

    private TextView tvDetailTeamName, tvDetailTeamSport, tvDetailDescription, tvDetailCapacity;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_details);

        tvDetailTeamName = findViewById(R.id.tvDetailTeamName);
        tvDetailTeamSport = findViewById(R.id.tvDetailTeamSport);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailCapacity = findViewById(R.id.tvDetailCapacity);

        db = FirebaseFirestore.getInstance();

        // Catch the Team ID passed from the previous screen
        String teamId = getIntent().getStringExtra("TEAM_ID");

        if (teamId != null) {
            loadTeamDetails(teamId);
        } else {
            Toast.makeText(this, "Error loading team", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadTeamDetails(String teamId) {
        db.collection("teams").document(teamId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Team team = documentSnapshot.toObject(Team.class);
                if (team != null) {
                    tvDetailTeamName.setText(team.getTeamName());
                    tvDetailTeamSport.setText(team.getSport());
                    tvDetailDescription.setText(team.getDescription());
                    tvDetailCapacity.setText("Max Capacity: " + team.getMaxCapacity() + " Players");
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load team data", Toast.LENGTH_SHORT).show();
        });
    }
}