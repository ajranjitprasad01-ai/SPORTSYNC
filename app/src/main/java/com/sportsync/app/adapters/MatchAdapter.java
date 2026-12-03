package com.sportsync.app.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sportsync.app.R;
import com.sportsync.app.activities.MatchLobbyActivity;
import com.sportsync.app.models.Match;
import java.util.List;

public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {

    private List<Match> matchList;

    public MatchAdapter(List<Match> matchList) {
        this.matchList = matchList;
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_match_card, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matchList.get(position);

        holder.tvCardMatchName.setText(match.getMatchName());
        holder.tvCardMatchSport.setText(match.getSport());
        holder.tvCardMatchDateTime.setText(match.getDate() + " at " + match.getTime());
        holder.tvCardMatchVenue.setText(match.getVenue());

        holder.btnViewLobby.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MatchLobbyActivity.class);
            intent.putExtra("MATCH_ID", match.getMatchId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return matchList.size();
    }

    public static class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView tvCardMatchName, tvCardMatchSport, tvCardMatchDateTime, tvCardMatchVenue;
        Button btnViewLobby;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCardMatchName = itemView.findViewById(R.id.tvCardMatchName);
            tvCardMatchSport = itemView.findViewById(R.id.tvCardMatchSport);
            tvCardMatchDateTime = itemView.findViewById(R.id.tvCardMatchDateTime);
            tvCardMatchVenue = itemView.findViewById(R.id.tvCardMatchVenue);
            btnViewLobby = itemView.findViewById(R.id.btnViewLobby);
        }
    }
}