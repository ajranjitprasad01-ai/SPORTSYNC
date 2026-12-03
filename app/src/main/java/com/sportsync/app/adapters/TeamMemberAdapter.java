package com.sportsync.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sportsync.app.R;
import com.sportsync.app.models.User;
import java.util.List;

public class TeamMemberAdapter extends RecyclerView.Adapter<TeamMemberAdapter.MemberViewHolder> {

    private List<User> memberList;

    public TeamMemberAdapter(List<User> memberList) {
        this.memberList = memberList;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_team_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        User user = memberList.get(position);
        holder.tvMemberName.setText(user.getFullName());

        // If we added "(Captain)" to the name in the Activity, set the role to Captain
        if (user.getFullName().contains("(Captain)")) {
            holder.tvMemberRole.setText("Team Captain");
            holder.tvMemberRole.setTextColor(android.graphics.Color.parseColor("#FF9800")); // Orange
        } else {
            holder.tvMemberRole.setText("Player");
            holder.tvMemberRole.setTextColor(android.graphics.Color.parseColor("#00E5FF")); // Blue
        }
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public static class MemberViewHolder extends RecyclerView.ViewHolder {
        TextView tvMemberName, tvMemberRole;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMemberName = itemView.findViewById(R.id.tvMemberName);
            tvMemberRole = itemView.findViewById(R.id.tvMemberRole);
        }
    }
}