package com.sportsync.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.sportsync.app.R;
import com.sportsync.app.models.Post;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private List<Post> postList;
    private Context context;

    public PostAdapter(Context context, List<Post> postList) {
        this.context = context;
        this.postList = postList;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_post_card, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = postList.get(position);

        holder.tvPostUserName.setText(post.getUserName());
        holder.tvPostCaption.setText(post.getCaption());
        holder.tvLikesCount.setText(post.getLikesCount() + " Likes");

        // Load Profile Avatar
        if (post.getUserProfileUrl() != null && !post.getUserProfileUrl().isEmpty()) {
            Glide.with(context).load(post.getUserProfileUrl()).into(holder.ivPostAvatar);
        } else {
            holder.ivPostAvatar.setImageResource(android.R.drawable.ic_menu_myplaces);
        }

        // Handle Media (Photo vs Video)
        if (post.isVideo()) {
            // It's a video! Show ExoPlayer, hide ImageView
            holder.ivPostImage.setVisibility(View.GONE);
            holder.pvPostVideo.setVisibility(View.VISIBLE);

            // Initialize ExoPlayer
            if (holder.exoPlayer == null) {
                holder.exoPlayer = new ExoPlayer.Builder(context).build();
                holder.pvPostVideo.setPlayer(holder.exoPlayer);
            }
            MediaItem mediaItem = MediaItem.fromUri(post.getMediaUrl());
            holder.exoPlayer.setMediaItem(mediaItem);
            holder.exoPlayer.prepare();
            // We do NOT auto-play so multiple videos don't play sound at once
        } else {
            // It's a photo! Show ImageView, hide ExoPlayer
            holder.pvPostVideo.setVisibility(View.GONE);
            holder.ivPostImage.setVisibility(View.VISIBLE);

            Glide.with(context).load(post.getMediaUrl()).into(holder.ivPostImage);
        }
        // Like Button Click Listener
        holder.btnLike.setOnClickListener(v -> {
            // Temporarily disable to prevent double-clicking
            holder.btnLike.setEnabled(false);

            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("posts")
                    .document(post.getPostId())
                    .update("likesCount", com.google.firebase.firestore.FieldValue.increment(1))
                    .addOnSuccessListener(aVoid -> holder.btnLike.setEnabled(true))
                    .addOnFailureListener(e -> holder.btnLike.setEnabled(true));
        });
    }

    // Crucial: Release the video player when the user scrolls past it to save memory
    @Override
    public void onViewRecycled(@NonNull PostViewHolder holder) {
        super.onViewRecycled(holder);
        if (holder.exoPlayer != null) {
            holder.exoPlayer.release();
            holder.exoPlayer = null;
            holder.pvPostVideo.setPlayer(null);
        }
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    public static class PostViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPostAvatar, ivPostImage, btnLike; // Added btnLike here!
        TextView tvPostUserName, tvPostCaption, tvLikesCount;
        PlayerView pvPostVideo;
        ExoPlayer exoPlayer;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPostAvatar = itemView.findViewById(R.id.ivPostAvatar);
            ivPostImage = itemView.findViewById(R.id.ivPostImage);
            tvPostUserName = itemView.findViewById(R.id.tvPostUserName);
            tvPostCaption = itemView.findViewById(R.id.tvPostCaption);
            tvLikesCount = itemView.findViewById(R.id.tvLikesCount);
            pvPostVideo = itemView.findViewById(R.id.pvPostVideo);
            btnLike = itemView.findViewById(R.id.btnLike); // Hooked up the button here!
        }
    }
}