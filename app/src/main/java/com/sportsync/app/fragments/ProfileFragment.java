package com.sportsync.app.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.sportsync.app.R;
import com.sportsync.app.activities.LoginActivity;

public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvProfileDetails;
    private TextView tvStatMatches, tvStatTeams, tvStatFriends;
    private ImageView ivProfilePicture;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private StorageReference storageRef;
    private String currentUserId;

    private final ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    uploadImageToFirebase(uri);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileDetails = view.findViewById(R.id.tvProfileDetails);
        ivProfilePicture = view.findViewById(R.id.ivProfilePicture);

        // Link the new Stat Views
        tvStatMatches = view.findViewById(R.id.tvStatMatches);
        tvStatTeams = view.findViewById(R.id.tvStatTeams);
        tvStatFriends = view.findViewById(R.id.tvStatFriends);

        Button btnLogout = view.findViewById(R.id.btnLogout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            loadUserProfile();
            loadRealTimeStats(); // Fetch the real numbers!
        }

        ivProfilePicture.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        btnLogout.setOnClickListener(v -> {
            // 1. Sign out of Firebase
            FirebaseAuth.getInstance().signOut();

            // 2. Safely route to LoginActivity and clear the background stack
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        Button btnManageTeamRequests = view.findViewById(R.id.btnManageTeamRequests);

        btnManageTeamRequests.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), com.sportsync.app.activities.ManageTeamRequestsActivity.class));
        });

        return view;
    }

    private void loadUserProfile() {
        db.collection("users").document(currentUserId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("fullName");
                        String city = documentSnapshot.getString("city");
                        String sport = documentSnapshot.getString("preferredSport");
                        String skill = documentSnapshot.getString("skillLevel");
                        String imageUrl = documentSnapshot.getString("profileImageUrl");

                        tvProfileName.setText(name);
                        tvProfileDetails.setText(sport + " • " + skill + "\n" + city);

                        if (imageUrl != null && !imageUrl.isEmpty()) {
                            Glide.with(this).load(imageUrl).into(ivProfilePicture);
                        }
                    }
                });
    }

    private void loadRealTimeStats() {
        // 1. Count Matches Joined
        db.collection("matchParticipants").whereEqualTo("userId", currentUserId)
                .get().addOnSuccessListener(query -> tvStatMatches.setText(String.valueOf(query.size())));

        // 2. Count Teams Captained
        db.collection("teams").whereEqualTo("captainId", currentUserId)
                .get().addOnSuccessListener(query -> tvStatTeams.setText(String.valueOf(query.size())));

        // 3. Count Total Friends (Requests Received + Requests Sent that are Accepted)
        db.collection("connectionRequests")
                .whereEqualTo("receiverId", currentUserId)
                .whereEqualTo("status", "accepted")
                .get().addOnSuccessListener(receivedDocs -> {
                    int receivedCount = receivedDocs.size();

                    db.collection("connectionRequests")
                            .whereEqualTo("senderId", currentUserId)
                            .whereEqualTo("status", "accepted")
                            .get().addOnSuccessListener(sentDocs -> {
                                int totalFriends = receivedCount + sentDocs.size();
                                tvStatFriends.setText(String.valueOf(totalFriends));
                            });
                });
    }

    private void uploadImageToFirebase(Uri imageUri) {
        Toast.makeText(getContext(), "Uploading image...", Toast.LENGTH_SHORT).show();
        StorageReference fileRef = storageRef.child("profile_images/" + currentUserId + ".jpg");

        fileRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
            fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String downloadUrl = uri.toString();
                db.collection("users").document(currentUserId)
                        .update("profileImageUrl", downloadUrl)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(getContext(), "Profile Picture Updated!", Toast.LENGTH_SHORT).show();
                            Glide.with(this).load(downloadUrl).into(ivProfilePicture);
                        });
            });
        }).addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to upload: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}