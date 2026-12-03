package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.Team;

public class CreateTeamActivity extends AppCompatActivity {

    private TextInputEditText etTeamName, etTeamSport, etTeamCapacity, etTeamDescription;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_team);

        db = FirebaseFirestore.getInstance();

        etTeamName = findViewById(R.id.etTeamName);
        etTeamSport = findViewById(R.id.etTeamSport);
        etTeamCapacity = findViewById(R.id.etTeamCapacity);
        etTeamDescription = findViewById(R.id.etTeamDescription);
        Button btnCreateTeam = findViewById(R.id.btnCreateTeam);

        btnCreateTeam.setOnClickListener(v -> createTeam());
    }

    private void createTeam() {
        String name = etTeamName.getText().toString().trim();
        String sport = etTeamSport.getText().toString().trim();
        String desc = etTeamDescription.getText().toString().trim();
        String capStr = etTeamCapacity.getText().toString().trim();

        if (name.isEmpty() || sport.isEmpty() || desc.isEmpty() || capStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String captainId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String teamId = db.collection("teams").document().getId(); // Generate unique ID
        int capacity = Integer.parseInt(capStr);

        Team newTeam = new Team(teamId, name, sport, desc, captainId, capacity);

        db.collection("teams").document(teamId).set(newTeam).addOnSuccessListener(aVoid -> {
            Toast.makeText(CreateTeamActivity.this, "Team Created Successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Closes activity and goes back to Teams tab
        });
    }
}