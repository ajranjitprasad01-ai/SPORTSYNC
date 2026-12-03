package com.sportsync.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.adapters.ChatListAdapter;
import com.sportsync.app.models.User;
import java.util.ArrayList;
import java.util.List;

public class ChatFragment extends Fragment {

    private RecyclerView rvChats;
    private TextView tvNoMessages;
    private ChatListAdapter adapter;
    private List<User> connectedUsersList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvChats = view.findViewById(R.id.rvChats);
        tvNoMessages = view.findViewById(R.id.tvNoMessages);

        rvChats.setLayoutManager(new LinearLayoutManager(getContext()));
        connectedUsersList = new ArrayList<>();
        adapter = new ChatListAdapter(connectedUsersList);
        rvChats.setAdapter(adapter);

        if (mAuth.getCurrentUser() != null) {
            currentUserId = mAuth.getCurrentUser().getUid();
            loadConnectedUsers();
        }

        return view;
    }

    private void loadConnectedUsers() {
        List<String> friendIds = new ArrayList<>();

        // 1. Find users who sent a request TO ME that is accepted
        db.collection("connectionRequests")
                .whereEqualTo("receiverId", currentUserId)
                .whereEqualTo("status", "accepted")
                .get().addOnSuccessListener(receivedDocs -> {
                    for (DocumentSnapshot doc : receivedDocs.getDocuments()) {
                        friendIds.add(doc.getString("senderId"));
                    }

                    // 2. Find users who I sent a request TO that is accepted
                    db.collection("connectionRequests")
                            .whereEqualTo("senderId", currentUserId)
                            .whereEqualTo("status", "accepted")
                            .get().addOnSuccessListener(sentDocs -> {
                                for (DocumentSnapshot doc : sentDocs.getDocuments()) {
                                    friendIds.add(doc.getString("receiverId"));
                                }

                                // 3. Now fetch the actual User profiles for those IDs
                                fetchUserDetails(friendIds);
                            });
                });
    }

    private void fetchUserDetails(List<String> friendIds) {
        if (friendIds.isEmpty()) {
            tvNoMessages.setVisibility(View.VISIBLE);
            return;
        }

        tvNoMessages.setVisibility(View.GONE);
        connectedUsersList.clear();

        for (String id : friendIds) {
            db.collection("users").document(id).get().addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    User user = doc.toObject(User.class);
                    if (user != null) {
                        connectedUsersList.add(user);
                        adapter.notifyDataSetChanged();
                    }
                }
            });
        }
    }
}