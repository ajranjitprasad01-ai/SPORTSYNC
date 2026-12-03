package com.sportsync.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.sportsync.app.R;
import com.sportsync.app.models.Match;
import com.sportsync.app.models.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatchLobbyActivity extends AppCompatActivity {

    private TextView tvLobbyMatchName, tvLobbySport, tvLobbyDateTime, tvLobbyVenue, tvLobbyCapacity;
    private Button btnJoinMatch, btnGenerateQR, btnScanQR, btnLiveScore, btnAutoBalance;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentMatchId;
    private String currentUserId;

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(new ScanContract(), result -> {
        if(result.getContents() != null) {
            if (result.getContents().equals(currentMatchId)) {
                recordAttendanceInDatabase();
            } else {
                Toast.makeText(this, "Invalid QR Code for this match!", Toast.LENGTH_LONG).show();
            }
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_lobby);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            currentUserId = mAuth.getCurrentUser().getUid();
        }

        tvLobbyMatchName = findViewById(R.id.tvLobbyMatchName);
        tvLobbySport = findViewById(R.id.tvLobbySport);
        tvLobbyDateTime = findViewById(R.id.tvLobbyDateTime);
        tvLobbyVenue = findViewById(R.id.tvLobbyVenue);
        tvLobbyCapacity = findViewById(R.id.tvLobbyCapacity);

        btnJoinMatch = findViewById(R.id.btnJoinMatch);
        btnGenerateQR = findViewById(R.id.btnGenerateQR);
        btnScanQR = findViewById(R.id.btnScanQR);
        btnLiveScore = findViewById(R.id.btnLiveScore);
        btnAutoBalance = findViewById(R.id.btnAutoBalance);

        currentMatchId = getIntent().getStringExtra("MATCH_ID");

        if (currentMatchId != null) {
            loadMatchDetails(currentMatchId);
            checkUserRole();
        }

        btnJoinMatch.setOnClickListener(v -> joinMatch());

        btnGenerateQR.setOnClickListener(v -> {
            Intent intent = new Intent(this, MatchQRActivity.class);
            intent.putExtra("MATCH_ID", currentMatchId);
            startActivity(intent);
        });

        btnScanQR.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Scan the Organizer's QR Code to Check-In");
            options.setBeepEnabled(true);
            barcodeLauncher.launch(options);
        });

        btnLiveScore.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScoreboardActivity.class);
            intent.putExtra("MATCH_ID", currentMatchId);
            startActivity(intent);
        });

        // The New Algorithm Button
        btnAutoBalance.setOnClickListener(v -> runAutoBalanceAlgorithm());
    }

    private void loadMatchDetails(String matchId) {
        db.collection("matches").document(matchId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                Match match = doc.toObject(Match.class);
                if (match != null) {
                    tvLobbyMatchName.setText(match.getMatchName());
                    tvLobbySport.setText(match.getSport());
                    tvLobbyDateTime.setText(match.getDate() + " at " + match.getTime());
                    tvLobbyVenue.setText("Venue: " + match.getVenue());
                    tvLobbyCapacity.setText("Players Required: " + match.getMaxPlayers());
                }
            }
        });
    }

    private void checkUserRole() {
        if (currentUserId == null) return;

        db.collection("matches").document(currentMatchId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String organizerId = doc.getString("organizerId");
                if (currentUserId.equals(organizerId)) {
                    btnJoinMatch.setVisibility(View.GONE);
                    btnGenerateQR.setVisibility(View.VISIBLE);
                    btnLiveScore.setVisibility(View.VISIBLE);
                    btnAutoBalance.setVisibility(View.VISIBLE); // Show Algorithm button to organizer
                } else {
                    String entryId = currentMatchId + "_" + currentUserId;
                    db.collection("matchParticipants").document(entryId).get().addOnSuccessListener(participantDoc -> {
                        if (participantDoc.exists()) {
                            btnJoinMatch.setEnabled(false);
                            btnJoinMatch.setText("Joined");
                            btnScanQR.setVisibility(View.VISIBLE);
                            btnLiveScore.setVisibility(View.VISIBLE);
                        } else {
                            btnJoinMatch.setVisibility(View.VISIBLE);
                        }
                    });
                }
            }
        });
    }

    private void joinMatch() {
        btnJoinMatch.setEnabled(false);
        btnJoinMatch.setText("Joining...");
        String entryId = currentMatchId + "_" + currentUserId;

        Map<String, Object> participation = new HashMap<>();
        participation.put("matchId", currentMatchId);
        participation.put("userId", currentUserId);
        participation.put("status", "joined");

        db.collection("matchParticipants").document(entryId).set(participation)
                .addOnSuccessListener(aVoid -> {
                    btnJoinMatch.setText("Joined");
                    btnScanQR.setVisibility(View.VISIBLE);
                    btnLiveScore.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Joined!", Toast.LENGTH_SHORT).show();
                });
    }

    private void recordAttendanceInDatabase() {
        String entryId = currentMatchId + "_" + currentUserId;
        db.collection("matchParticipants").document(entryId)
                .update("attendance", "checked-in", "checkInTime", FieldValue.serverTimestamp())
                .addOnSuccessListener(aVoid -> {
                    btnScanQR.setEnabled(false);
                    btnScanQR.setText("Checked-In ✓");
                });
    }

    // --- ALGORITHM LOGIC ---
    private void runAutoBalanceAlgorithm() {
        Toast.makeText(this, "Calculating balance...", Toast.LENGTH_SHORT).show();

        // 1. Fetch all participants for this match
        db.collection("matchParticipants").whereEqualTo("matchId", currentMatchId).get().addOnSuccessListener(queryDocs -> {
            List<String> participantIds = new ArrayList<>();
            for (DocumentSnapshot doc : queryDocs.getDocuments()) {
                participantIds.add(doc.getString("userId"));
            }

            // Add organizer as well since they play too
            if (!participantIds.contains(currentUserId)) participantIds.add(currentUserId);

            if (participantIds.size() < 2) {
                Toast.makeText(this, "Need at least 2 players to balance teams!", Toast.LENGTH_LONG).show();
                return;
            }

            // 2. Fetch their actual User Profiles to get Skill Levels
            db.collection("users").whereIn("userId", participantIds).get().addOnSuccessListener(userDocs -> {
                List<User> players = new ArrayList<>();
                for (DocumentSnapshot doc : userDocs.getDocuments()) {
                    User u = doc.toObject(User.class);
                    if (u != null) players.add(u);
                }

                // 3. Sort players by Skill Level (Pro -> Intermediate -> Beginner)
                Collections.sort(players, (p1, p2) -> getSkillWeight(p2.getSkillLevel()) - getSkillWeight(p1.getSkillLevel()));

                // 4. Distribute evenly using a snake draft
                StringBuilder teamA = new StringBuilder("TEAM A:\n");
                StringBuilder teamB = new StringBuilder("TEAM B:\n");

                for (int i = 0; i < players.size(); i++) {
                    String playerDisplay = "- " + players.get(i).getFullName() + " (" + players.get(i).getSkillLevel() + ")\n";
                    if (i % 2 == 0) teamA.append(playerDisplay);
                    else teamB.append(playerDisplay);
                }

                // 5. Display the calculated teams
                new AlertDialog.Builder(this)
                        .setTitle("Auto-Balanced Teams")
                        .setMessage(teamA.toString() + "\n\n" + teamB.toString())
                        .setPositiveButton("Awesome", null)
                        .show();
            });
        });
    }

    private int getSkillWeight(String skill) {
        if (skill == null) return 1;
        skill = skill.toLowerCase();
        if (skill.contains("pro") || skill.contains("expert")) return 3;
        if (skill.contains("intermediate")) return 2;
        return 1; // Beginner
    }
}