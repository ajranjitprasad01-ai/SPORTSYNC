package com.sportsync.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.sportsync.app.R;
import com.sportsync.app.adapters.PostAdapter;
import com.sportsync.app.models.Post;
import java.util.ArrayList;
import java.util.List;

public class LockerRoomActivity extends AppCompatActivity {

    private RecyclerView rvSocialFeed;
    private PostAdapter postAdapter;
    private List<Post> postList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locker_room);

        db = FirebaseFirestore.getInstance();

        findViewById(R.id.ivBackFromLocker).setOnClickListener(v -> finish());

        rvSocialFeed = findViewById(R.id.rvSocialFeed);
        rvSocialFeed.setLayoutManager(new LinearLayoutManager(this));

        postList = new ArrayList<>();
        postAdapter = new PostAdapter(this, postList);
        rvSocialFeed.setAdapter(postAdapter);

        findViewById(R.id.fabCreatePost).setOnClickListener(v -> {
            // Replace the Toast with this Intent
            startActivity(new Intent(LockerRoomActivity.this, CreatePostActivity.class));
        });

        loadPosts();
    }

    private void loadPosts() {
        // Fetch posts ordered by newest first
        db.collection("posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Failed to load feed", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value != null) {
                        postList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Post post = doc.toObject(Post.class);
                            if (post != null) {
                                postList.add(post);
                            }
                        }
                        postAdapter.notifyDataSetChanged();
                    }
                });
    }
}