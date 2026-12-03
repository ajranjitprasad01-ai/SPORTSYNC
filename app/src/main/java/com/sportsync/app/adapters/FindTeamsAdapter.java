package com.sportsync.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.Team;
import com.sportsync.app.models.TeamJoinRequest;
import java.util.List;
import java.util.UUID;

public class FindTeamsAdapter extends RecyclerView.Adapter<FindTeamsAdapter.TeamViewHolder> {

    private List<Team> teamList;
    private FirebaseFirestore db;
    private String currentUserId;

    public FindTeamsAdapter(List<Team> teamList) {
        this.teamList = teamList;
        this.db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Uses your exact existing XML layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_team_card, parent, false);
        return new TeamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        Team team = teamList.get(position);

        holder.tvTeamName.setText(team.getTeamName());
        holder.tvTeamSport.setText(team.getSport());
        holder.tvTeamCapacity.setText("Capacity: " + team.getMaxPlayers());

        // Hide the button completely if the current user is already the captain
        if (currentUserId != null && currentUserId.equals(team.getCaptainId())) {
            holder.btnViewTeam.setVisibility(View.GONE);
            return;
        } else {
            holder.btnViewTeam.setVisibility(View.VISIBLE);
        }

        // STEP B: Check if the user is already a member of the team safely
        boolean isMember = false;
        if (team.getMembers() != null) {
            isMember = team.getMembers().contains(currentUserId);
        }

        if (isMember) {
            holder.btnViewTeam.setText("Joined ✓");
            holder.btnViewTeam.setEnabled(false);
        } else {
            holder.btnViewTeam.setText("Request to Join");
            holder.btnViewTeam.setEnabled(true);
        }

        holder.btnViewTeam.setOnClickListener(v -> {
            holder.btnViewTeam.setEnabled(false);
            holder.btnViewTeam.setText("Sending...");

            String requestId = UUID.randomUUID().toString();
            TeamJoinRequest request = new TeamJoinRequest(
                    requestId, team.getTeamId(), team.getTeamName(),
                    currentUserId, team.getCaptainId(), "pending"
            );

            db.collection("teamJoinRequests").document(requestId).set(request)
                    .addOnSuccessListener(aVoid -> {
                        holder.btnViewTeam.setText("Requested ✓");
                        Toast.makeText(v.getContext(), "Request sent to Captain!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        holder.btnViewTeam.setEnabled(true);
                        holder.btnViewTeam.setText("Request to Join");
                    });
        });
    }

    @Override
    public int getItemCount() {
        return teamList.size();
    }

    public static class TeamViewHolder extends RecyclerView.ViewHolder {
        TextView tvTeamName, tvTeamSport, tvTeamCapacity;
        Button btnViewTeam;

        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            // Matches your exact XML IDs
            tvTeamName = itemView.findViewById(R.id.tvTeamName);
            tvTeamSport = itemView.findViewById(R.id.tvTeamSport);
            tvTeamCapacity = itemView.findViewById(R.id.tvTeamCapacity);
            btnViewTeam = itemView.findViewById(R.id.btnViewTeam);
        }
    }
}