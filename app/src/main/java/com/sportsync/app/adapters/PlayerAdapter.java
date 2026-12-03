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
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.User;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder> {

    private List<User> userList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    public PlayerAdapter(List<User> userList) {
        this.userList = userList;
        this.db = FirebaseFirestore.getInstance();
        this.mAuth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player_card, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        User user = userList.get(position);
        // Tapping the card opens the Chat Room!
        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), com.sportsync.app.activities.ChatActivity.class);
            intent.putExtra("OTHER_USER_ID", user.getUserId());
            intent.putExtra("OTHER_USER_NAME", user.getFullName());
            v.getContext().startActivity(intent);
        });

        holder.tvPlayerName.setText(user.getFullName());
        holder.tvPlayerSport.setText(user.getPreferredSport() + " • " + user.getSkillLevel());
        holder.tvPlayerCity.setText(user.getCity());

        holder.btnConnect.setOnClickListener(v -> {
            if (mAuth.getCurrentUser() == null) return;

            // 1. Immediately update UI to prevent double-clicking
            holder.btnConnect.setEnabled(false);
            holder.btnConnect.setText("Sending...");

            // 2. Prepare data for Firestore
            String senderId = mAuth.getCurrentUser().getUid();
            String receiverId = user.getUserId();
            String documentId = senderId + "_" + receiverId; // Unique ID so they can't spam requests

            Map<String, Object> request = new HashMap<>();
            request.put("senderId", senderId);
            request.put("receiverId", receiverId);
            request.put("status", "pending");
            request.put("timestamp", FieldValue.serverTimestamp());

            // 3. Send to Firestore database
            db.collection("connectionRequests").document(documentId).set(request)
                    .addOnSuccessListener(aVoid -> {
                        holder.btnConnect.setText("Pending");
                        Toast.makeText(v.getContext(), "Request sent to " + user.getFullName(), Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        // Re-enable button if it fails
                        holder.btnConnect.setEnabled(true);
                        holder.btnConnect.setText("Connect");
                        Toast.makeText(v.getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlayerName, tvPlayerSport, tvPlayerCity;
        Button btnConnect;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlayerName = itemView.findViewById(R.id.tvPlayerName);
            tvPlayerSport = itemView.findViewById(R.id.tvPlayerSport);
            tvPlayerCity = itemView.findViewById(R.id.tvPlayerCity);
            btnConnect = itemView.findViewById(R.id.btnConnect);
        }
    }
}