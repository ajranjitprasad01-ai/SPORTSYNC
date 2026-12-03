package com.sportsync.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.activities.CreateMatchActivity;
import com.sportsync.app.activities.LockerRoomActivity;
import com.sportsync.app.activities.VenueMapActivity;
import com.sportsync.app.adapters.RequestAdapter;
import com.sportsync.app.models.ConnectionRequest;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView rvRequests;
    private RequestAdapter adapter;
    private List<ConnectionRequest> requestList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUserId;
    private TextView tvWelcomeName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        tvWelcomeName = view.findViewById(R.id.tvWelcomeName);

        if (mAuth.getCurrentUser() != null) {
            currentUserId = mAuth.getCurrentUser().getUid();
            fetchUserName();
        }

        rvRequests = view.findViewById(R.id.rvRequests);
        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));
        requestList = new ArrayList<>();
        adapter = new RequestAdapter(requestList);
        rvRequests.setAdapter(adapter);

        loadConnectionRequests();

        // Wire up the new Grid Cards
        MaterialCardView cardMap = view.findViewById(R.id.cardMap);
        MaterialCardView cardHostMatch = view.findViewById(R.id.cardHostMatch);
        MaterialCardView cardLockerRoom = view.findViewById(R.id.cardLockerRoom);
        MaterialCardView cardFindTeams = view.findViewById(R.id.cardFindTeams); // ADD THIS

        cardMap.setOnClickListener(v -> startActivity(new Intent(getActivity(), VenueMapActivity.class)));
        cardHostMatch.setOnClickListener(v -> startActivity(new Intent(getActivity(), CreateMatchActivity.class)));
        cardLockerRoom.setOnClickListener(v -> startActivity(new Intent(getActivity(), LockerRoomActivity.class)));

        // ADD THIS
        cardFindTeams.setOnClickListener(v -> startActivity(new Intent(getActivity(), com.sportsync.app.activities.FindTeamsActivity.class)));
        return view;
    }

    private void fetchUserName() {
        db.collection("users").document(currentUserId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String fullName = doc.getString("fullName");
                if (fullName != null) {
                    // Get just the first name for a friendly greeting
                    String firstName = fullName.split(" ")[0];
                    tvWelcomeName.setText("Hi, " + firstName + "!");
                }
            }
        });
    }

    private void loadConnectionRequests() {
        if (currentUserId == null) return;

        db.collection("connectionRequests")
                .whereEqualTo("receiverId", currentUserId)
                .whereEqualTo("status", "pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    requestList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ConnectionRequest req = doc.toObject(ConnectionRequest.class);
                        if (req != null) {
                            // ADD THIS EXACT LINE HERE (Step 2)
                            req.setDocumentId(doc.getId());

                            requestList.add(req);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}