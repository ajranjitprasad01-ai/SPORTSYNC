package com.sportsync.app.adapters;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.sportsync.app.R;
import com.sportsync.app.models.ChatMessage;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<ChatMessage> messageList;
    private String currentUserId;

    public MessageAdapter(List<ChatMessage> messageList) {
        this.messageList = messageList;
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage chatMessage = messageList.get(position);
        holder.tvMessageText.setText(chatMessage.getMessage());

        // Check if I sent this message, or if the other person sent it
        if (chatMessage.getSenderId().equals(currentUserId)) {
            // Sent by ME: Align to the RIGHT, color it ORANGE
            holder.messageContainer.setGravity(Gravity.END);
            holder.tvMessageText.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B00")));
        } else {
            // Sent by THEM: Align to the LEFT, color it DARK GRAY
            holder.messageContainer.setGravity(Gravity.START);
            holder.tvMessageText.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E2124")));
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout messageContainer;
        TextView tvMessageText;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageContainer = itemView.findViewById(R.id.messageContainer);
            tvMessageText = itemView.findViewById(R.id.tvMessageText);
        }
    }
}