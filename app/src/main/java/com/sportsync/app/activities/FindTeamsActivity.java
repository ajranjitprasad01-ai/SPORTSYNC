package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.adapters.FindTeamsAdapter;
import com.sportsync.app.models.Team;
import java.util.ArrayList;
import java.util.List;

public class FindTeamsActivity extends AppCompatActivity {

    private RecyclerView rvFindTeams;
    private FindTeamsAdapter adapter;
    private List<Team> teamList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_teams);

        findViewById(R.id.ivBackFindTeams).setOnClickListener(v -> finish());

        rvFindTeams = findViewById(R.id.rvFindTeams);
        rvFindTeams.setLayoutManager(new LinearLayoutManager(this));

        teamList = new ArrayList<>();
        adapter = new FindTeamsAdapter(teamList);
        rvFindTeams.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadAllTeams();
    }

    private void loadAllTeams() {
        // Fetch all teams in the database
        db.collection("teams").get().addOnSuccessListener(queryDocumentSnapshots -> {
            teamList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                Team team = doc.toObject(Team.class);
                if (team != null) {
                    teamList.add(team);
                }
            }
            adapter.notifyDataSetChanged();

            if (teamList.isEmpty()) {
                Toast.makeText(this, "No teams found. Try hosting one!", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error loading teams", Toast.LENGTH_SHORT).show()
        );
    }
}