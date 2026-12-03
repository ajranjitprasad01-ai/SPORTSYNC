package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.Match;

public class CreateMatchActivity extends AppCompatActivity {

    private TextInputEditText etMatchName, etMatchSport, etMatchDate, etMatchTime, etMatchVenue, etMatchCapacity;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_match);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etMatchName = findViewById(R.id.etMatchName);
        etMatchSport = findViewById(R.id.etMatchSport);
        etMatchDate = findViewById(R.id.etMatchDate);
        etMatchTime = findViewById(R.id.etMatchTime);
        etMatchVenue = findViewById(R.id.etMatchVenue);
        etMatchCapacity = findViewById(R.id.etMatchCapacity);
        Button btnCreateMatch = findViewById(R.id.btnCreateMatch);

        btnCreateMatch.setOnClickListener(v -> saveMatchToDatabase());
    }

    private void saveMatchToDatabase() {
        String name = etMatchName.getText().toString().trim();
        String sport = etMatchSport.getText().toString().trim();
        String date = etMatchDate.getText().toString().trim();
        String time = etMatchTime.getText().toString().trim();
        String venue = etMatchVenue.getText().toString().trim();
        String capStr = etMatchCapacity.getText().toString().trim();

        if (name.isEmpty() || sport.isEmpty() || date.isEmpty() || time.isEmpty() || venue.isEmpty() || capStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mAuth.getCurrentUser() == null) return;

        String organizerId = mAuth.getCurrentUser().getUid();
        String matchId = db.collection("matches").document().getId(); // Auto-generate ID
        int maxPlayers = Integer.parseInt(capStr);

        Match newMatch = new Match(matchId, name, sport, date, time, venue, maxPlayers, organizerId);

        // Save to "matches" collection
        db.collection("matches").document(matchId).set(newMatch).addOnSuccessListener(aVoid -> {
            Toast.makeText(CreateMatchActivity.this, "Match Hosted Successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(CreateMatchActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}