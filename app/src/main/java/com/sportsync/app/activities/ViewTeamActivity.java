package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.adapters.TeamMemberAdapter;
import com.sportsync.app.models.User;
import java.util.ArrayList;
import java.util.List;

public class ViewTeamActivity extends AppCompatActivity {

    private RecyclerView rvTeamMembers;
    private TeamMemberAdapter adapter;
    private List<User> memberList;
    private FirebaseFirestore db;
    private String teamId;
    private String captainId;
    private String teamName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_team);

        teamId = getIntent().getStringExtra("TEAM_ID");
        captainId = getIntent().getStringExtra("CAPTAIN_ID");
        teamName = getIntent().getStringExtra("TEAM_NAME");

        TextView tvRosterTeamName = findViewById(R.id.tvRosterTeamName);
        if (teamName != null) tvRosterTeamName.setText(teamName + " Roster");

        findViewById(R.id.ivBackViewTeam).setOnClickListener(v -> finish());

        rvTeamMembers = findViewById(R.id.rvTeamMembers);
        rvTeamMembers.setLayoutManager(new LinearLayoutManager(this));

        memberList = new ArrayList<>();
        adapter = new TeamMemberAdapter(memberList);
        rvTeamMembers.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        if (teamId != null && captainId != null) {
            loadRoster();
        }
    }

    private void loadRoster() {
        memberList.clear();

        // 1. Fetch the Captain First
        db.collection("users").document(captainId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                User captain = doc.toObject(User.class);
                if (captain != null) {
                    captain.setFullName(captain.getFullName() + " (Captain)");
                    memberList.add(captain);
                    adapter.notifyDataSetChanged();
                }
            }
        });

        // 2. Fetch all members who had an "accepted" request
        db.collection("teamJoinRequests")
                .whereEqualTo("teamId", teamId)
                .whereEqualTo("status", "accepted")
                .get().addOnSuccessListener(query -> {
                    for (DocumentSnapshot reqDoc : query.getDocuments()) {
                        String userId = reqDoc.getString("userId");
                        if (userId != null) {
                            db.collection("users").document(userId).get().addOnSuccessListener(userDoc -> {
                                if (userDoc.exists()) {
                                    User player = userDoc.toObject(User.class);
                                    if (player != null) {
                                        memberList.add(player);
                                        adapter.notifyDataSetChanged();
                                    }
                                }
                            });
                        }
                    }
                });
    }
}