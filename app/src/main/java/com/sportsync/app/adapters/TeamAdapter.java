package com.sportsync.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sportsync.app.R;
import com.sportsync.app.models.Team;
import java.util.List;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder> {

    private List<Team> teamList;

    public TeamAdapter(List<Team> teamList) {
        this.teamList = teamList;
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_team_card, parent, false);
        return new TeamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        Team team = teamList.get(position);

        holder.tvTeamName.setText(team.getTeamName());
        holder.tvTeamSport.setText(team.getSport());
        holder.tvTeamCapacity.setText("Max Capacity: " + team.getMaxCapacity());

        holder.btnViewTeam.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), com.sportsync.app.activities.ViewTeamActivity.class);
            intent.putExtra("TEAM_ID", team.getTeamId());
            intent.putExtra("CAPTAIN_ID", team.getCaptainId());
            intent.putExtra("TEAM_NAME", team.getTeamName());
            v.getContext().startActivity(intent);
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
            tvTeamName = itemView.findViewById(R.id.tvTeamName);
            tvTeamSport = itemView.findViewById(R.id.tvTeamSport);
            tvTeamCapacity = itemView.findViewById(R.id.tvTeamCapacity);
            btnViewTeam = itemView.findViewById(R.id.btnViewTeam);
        }
    }
}