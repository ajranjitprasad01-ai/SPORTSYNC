package com.sportsync.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.activities.CreateTeamActivity;
import com.sportsync.app.adapters.TeamAdapter;
import com.sportsync.app.models.Team;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TeamsFragment extends Fragment {

    private RecyclerView rvTeams;
    private TeamAdapter teamAdapter;
    private List<Team> teamList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // We use a Set to ensure we don't show duplicate teams
    private Set<String> loadedTeamIds;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_teams, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvTeams = view.findViewById(R.id.rvTeams);
        rvTeams.setLayoutManager(new LinearLayoutManager(getContext()));
        teamList = new ArrayList<>();
        loadedTeamIds = new HashSet<>();
        teamAdapter = new TeamAdapter(teamList);
        rvTeams.setAdapter(teamAdapter);

        FloatingActionButton fab = view.findViewById(R.id.fabCreateTeam);
        fab.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), CreateTeamActivity.class));
        });

        loadMyTeams();

        return view;
    }

    private void loadMyTeams() {
        if (mAuth.getCurrentUser() == null) return;
        String myUserId = mAuth.getCurrentUser().getUid();

        // CLEAR the list when reloading
        teamList.clear();
        loadedTeamIds.clear();

        // QUERY 1: Load teams where I am the Captain
        db.collection("teams")
                .whereEqualTo("captainId", myUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Team team = doc.toObject(Team.class);
                            if (team != null && !loadedTeamIds.contains(team.getTeamId())) {
                                teamList.add(team);
                                loadedTeamIds.add(team.getTeamId());
                            }
                        }
                        teamAdapter.notifyDataSetChanged();
                    }
                });

        // QUERY 2: Load teams where I am a Member (Player)
        db.collection("teams")
                .whereArrayContains("members", myUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Team team = doc.toObject(Team.class);
                            // Avoid duplicates just in case the captain is also in the members array
                            if (team != null && !loadedTeamIds.contains(team.getTeamId())) {
                                teamList.add(team);
                                loadedTeamIds.add(team.getTeamId());
                            }
                        }
                        teamAdapter.notifyDataSetChanged();
                    }
                });
    }
}