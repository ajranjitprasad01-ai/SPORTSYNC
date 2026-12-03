package com.sportsync.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.ConnectionRequest;
import com.sportsync.app.models.User;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private List<ConnectionRequest> requestList;
    private FirebaseFirestore db;

    public RequestAdapter(List<ConnectionRequest> requestList) {
        this.requestList = requestList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request_card, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        ConnectionRequest request = requestList.get(position);

        // Fetch the sender's actual User profile to get their name
        db.collection("users").document(request.getSenderId()).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                User sender = doc.toObject(User.class);
                if (sender != null) {
                    holder.tvRequesterName.setText(sender.getFullName());
                }
            }
        });

        // When Accept is clicked
        holder.btnAccept.setOnClickListener(v -> {
            String docId = request.getDocumentId();

            if (docId != null && !docId.isEmpty()) {
                holder.btnAccept.setEnabled(false);
                holder.btnReject.setEnabled(false);
                holder.btnAccept.setText("Accepted ✓");

                db.collection("connectionRequests").document(docId)
                        .update("status", "accepted")
                        .addOnSuccessListener(aVoid -> {
                            int actualPosition = holder.getAdapterPosition();
                            // Safely remove the item without crashing
                            if (actualPosition != RecyclerView.NO_POSITION && actualPosition < requestList.size()) {
                                requestList.remove(actualPosition);
                                notifyItemRemoved(actualPosition);
                                notifyItemRangeChanged(actualPosition, requestList.size());
                            }
                        });
            }
        });

        // When Reject is clicked
        holder.btnReject.setOnClickListener(v -> {
            String docId = request.getDocumentId();

            if (docId != null && !docId.isEmpty()) {
                holder.btnAccept.setEnabled(false);
                holder.btnReject.setEnabled(false);
                holder.btnReject.setText("Rejected");

                db.collection("connectionRequests").document(docId)
                        .update("status", "declined")
                        .addOnSuccessListener(aVoid -> {
                            int actualPosition = holder.getAdapterPosition();
                            // Safely remove the item without crashing
                            if (actualPosition != RecyclerView.NO_POSITION && actualPosition < requestList.size()) {
                                requestList.remove(actualPosition);
                                notifyItemRemoved(actualPosition);
                                notifyItemRangeChanged(actualPosition, requestList.size());
                            }
                        });
            }
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequesterName;
        Button btnAccept, btnReject;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            // These IDs now perfectly match your existing XML!
            tvRequesterName = itemView.findViewById(R.id.tvRequesterName);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}