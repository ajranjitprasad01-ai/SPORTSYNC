package com.sportsync.app.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sportsync.app.R;
import com.sportsync.app.activities.ChatActivity;
import com.sportsync.app.models.User;
import java.util.List;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ThreadViewHolder> {

    private List<User> connectedUsers;

    public ChatListAdapter(List<User> connectedUsers) {
        this.connectedUsers = connectedUsers;
    }

    @NonNull
    @Override
    public ThreadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_thread, parent, false);
        return new ThreadViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ThreadViewHolder holder, int position) {
        User user = connectedUsers.get(position);
        holder.tvThreadName.setText(user.getFullName());

        // When you click their name, it opens the Chat Room
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ChatActivity.class);
            intent.putExtra("OTHER_USER_ID", user.getUserId());
            intent.putExtra("OTHER_USER_NAME", user.getFullName());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return connectedUsers.size();
    }

    public static class ThreadViewHolder extends RecyclerView.ViewHolder {
        TextView tvThreadName;

        public ThreadViewHolder(@NonNull View itemView) {
            super(itemView);
            tvThreadName = itemView.findViewById(R.id.tvThreadName);
        }
    }
}