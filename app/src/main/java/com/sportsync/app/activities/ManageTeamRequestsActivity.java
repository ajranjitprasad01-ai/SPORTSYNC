package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.adapters.TeamRequestAdapter;
import com.sportsync.app.models.TeamJoinRequest;
import java.util.ArrayList;
import java.util.List;

public class ManageTeamRequestsActivity extends AppCompatActivity {

    private RecyclerView rvTeamRequests;
    private TeamRequestAdapter adapter;
    private List<TeamJoinRequest> requestList;
    private FirebaseFirestore db;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // We can reuse the Find Teams layout because it's just a simple list with a header!
        setContentView(R.layout.activity_find_teams);

        // Update header text programmatically
        android.widget.TextView title = findViewById(R.id.ivBackFindTeams).getRootView().findViewWithTag("title");
        // We'll just rely on the layout, but let's change the Recycler setup

        findViewById(R.id.ivBackFindTeams).setOnClickListener(v -> finish());

        rvTeamRequests = findViewById(R.id.rvFindTeams);
        rvTeamRequests.setLayoutManager(new LinearLayoutManager(this));

        requestList = new ArrayList<>();
        adapter = new TeamRequestAdapter(requestList);
        rvTeamRequests.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            loadTeamRequests();
        }
    }

    private void loadTeamRequests() {
        // Fetch only requests meant for THIS captain that are still pending
        db.collection("teamJoinRequests")
                .whereEqualTo("captainId", currentUserId)
                .whereEqualTo("status", "pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    requestList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        TeamJoinRequest req = doc.toObject(TeamJoinRequest.class);
                        if (req != null) requestList.add(req);
                    }
                    adapter.notifyDataSetChanged();

                    if (requestList.isEmpty()) {
                        Toast.makeText(this, "No pending team requests", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}