package com.sportsync.app.fragments;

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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.adapters.MatchAdapter;
import com.sportsync.app.adapters.PlayerAdapter;
import com.sportsync.app.models.Match;
import com.sportsync.app.models.User;
import java.util.ArrayList;
import java.util.List;

public class DiscoverFragment extends Fragment {

    private RecyclerView rvPlayers, rvMatches;
    private PlayerAdapter playerAdapter;
    private MatchAdapter matchAdapter;

    private List<User> userList;
    private List<Match> matchList;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_discover, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize Matches RecyclerView (Horizontal)
        rvMatches = view.findViewById(R.id.rvMatches);
        matchList = new ArrayList<>();
        matchAdapter = new MatchAdapter(matchList);
        rvMatches.setAdapter(matchAdapter);

        // Initialize Players RecyclerView (Vertical)
        rvPlayers = view.findViewById(R.id.rvPlayers);
        rvPlayers.setLayoutManager(new LinearLayoutManager(getContext()));
        userList = new ArrayList<>();
        playerAdapter = new PlayerAdapter(userList);
        rvPlayers.setAdapter(playerAdapter);

        loadPlayers();
        loadMatches();

        return view;
    }

    private void loadMatches() {
        db.collection("matches").get().addOnSuccessListener(queryDocumentSnapshots -> {
            matchList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                Match match = doc.toObject(Match.class);
                if (match != null) {
                    matchList.add(match);
                }
            }
            matchAdapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Failed to load matches", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadPlayers() {
        String currentUserId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "";
        db.collection("users").get().addOnSuccessListener(queryDocumentSnapshots -> {
            userList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                User user = doc.toObject(User.class);
                if (user != null && !user.getUserId().equals(currentUserId)) {
                    userList.add(user);
                }
            }
            playerAdapter.notifyDataSetChanged();
        });
    }
}