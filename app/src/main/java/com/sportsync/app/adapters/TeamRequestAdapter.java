package com.sportsync.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FieldValue; // ADDED: Required for arrayUnion
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.TeamJoinRequest;
import com.sportsync.app.models.User;
import java.util.List;

public class TeamRequestAdapter extends RecyclerView.Adapter<TeamRequestAdapter.RequestViewHolder> {

    private List<TeamJoinRequest> requestList;
    private FirebaseFirestore db;

    public TeamRequestAdapter(List<TeamJoinRequest> requestList) {
        this.requestList = requestList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_team_request_card, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        TeamJoinRequest request = requestList.get(position);

        holder.tvTargetTeam.setText("wants to join " + request.getTeamName());

        // Fetch the player's name
        db.collection("users").document(request.getUserId()).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                User user = doc.toObject(User.class);
                if (user != null) {
                    holder.tvRequesterInfo.setText(user.getFullName());
                }
            }
        });

        // STEP A COMPLETED: Accept Button Update
        // STEP A COMPLETED: Accept Button Update
        holder.btnAcceptJoin.setOnClickListener(v -> {
            holder.btnAcceptJoin.setEnabled(false);
            holder.btnRejectJoin.setEnabled(false);
            holder.btnAcceptJoin.setText("Accepted ✓");

            // CRUCIAL: Get the player's ID before doing anything else
            String playerToJoinId = request.getUserId();

            // 1. Update the request status
            db.collection("teamJoinRequests").document(request.getRequestId())
                    .update("status", "accepted")
                    .addOnSuccessListener(aVoid -> {

                        // 2. CHECK if the ID is valid before pushing to the array
                        if (playerToJoinId != null && !playerToJoinId.trim().isEmpty()) {

                            // Push the user into the actual Team document's "members" list
                            db.collection("teams").document(request.getTeamId())
                                    .update("members", FieldValue.arrayUnion(playerToJoinId))
                                    .addOnSuccessListener(aVoid2 -> {

                                        // 3. Safely remove the request from the captain's screen
                                        int actualPosition = holder.getAdapterPosition();
                                        if (actualPosition != RecyclerView.NO_POSITION && actualPosition < requestList.size()) {
                                            requestList.remove(actualPosition);
                                            notifyItemRemoved(actualPosition);
                                            notifyItemRangeChanged(actualPosition, requestList.size());
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        // Print error if the array push fails
                                        System.out.println("FIREBASE ERROR: Array union failed - " + e.getMessage());
                                    });
                        } else {
                            System.out.println("FIREBASE ERROR: playerToJoinId is null or empty!");
                        }
                    });
        });

        holder.btnRejectJoin.setOnClickListener(v -> {
            holder.btnAcceptJoin.setEnabled(false);
            holder.btnRejectJoin.setEnabled(false);
            holder.btnRejectJoin.setText("Rejected");

            db.collection("teamJoinRequests").document(request.getRequestId())
                    .update("status", "rejected")
                    .addOnSuccessListener(aVoid -> {
                        int actualPosition = holder.getAdapterPosition();
                        if (actualPosition != RecyclerView.NO_POSITION && actualPosition < requestList.size()) {
                            requestList.remove(actualPosition);
                            notifyItemRemoved(actualPosition);
                            notifyItemRangeChanged(actualPosition, requestList.size());
                        }
                    });
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequesterInfo, tvTargetTeam;
        Button btnAcceptJoin, btnRejectJoin;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequesterInfo = itemView.findViewById(R.id.tvRequesterInfo);
            tvTargetTeam = itemView.findViewById(R.id.tvTargetTeam);
            btnAcceptJoin = itemView.findViewById(R.id.btnAcceptJoin);
            btnRejectJoin = itemView.findViewById(R.id.btnRejectJoin);
        }
    }
}