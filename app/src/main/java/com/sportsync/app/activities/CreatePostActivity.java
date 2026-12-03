package com.sportsync.app.activities;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.sportsync.app.R;
import com.sportsync.app.models.Post;
import com.sportsync.app.models.User;
import java.util.Date;
import java.util.UUID;

public class CreatePostActivity extends AppCompatActivity {

    private ImageView ivPreviewImage;
    private PlayerView pvPreviewVideo;
    private TextView tvPreviewHint;
    private EditText etPostCaption;
    private Button btnUploadPost;

    private ExoPlayer exoPlayer;
    private Uri selectedMediaUri = null;
    private boolean isSelectedMediaVideo = false;

    private FirebaseFirestore db;
    private StorageReference storageRef;
    private String currentUserId;
    private User currentUserData;

    // Advanced launcher to select either photos or videos
    private final ActivityResultLauncher<String[]> mediaPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    selectedMediaUri = uri;
                    // Keep permission to read this file
                    getContentResolver().takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    handleSelectedMedia();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            fetchCurrentUserProfile();
        }

        ivPreviewImage = findViewById(R.id.ivPreviewImage);
        pvPreviewVideo = findViewById(R.id.pvPreviewVideo);
        tvPreviewHint = findViewById(R.id.tvPreviewHint);
        etPostCaption = findViewById(R.id.etPostCaption);
        btnUploadPost = findViewById(R.id.btnUploadPost);

        findViewById(R.id.ivBackFromCreate).setOnClickListener(v -> finish());

        findViewById(R.id.btnSelectMedia).setOnClickListener(v -> {
            // Request both images and videos
            mediaPickerLauncher.launch(new String[]{"image/*", "video/*"});
        });

        btnUploadPost.setOnClickListener(v -> uploadToFirebase());
    }

    private void handleSelectedMedia() {
        if (selectedMediaUri == null) return;

        tvPreviewHint.setVisibility(View.GONE);
        btnUploadPost.setEnabled(true);

        // Determine if it is a video by checking the MIME type
        String mimeType = getContentResolver().getType(selectedMediaUri);
        isSelectedMediaVideo = mimeType != null && mimeType.startsWith("video/");

        if (isSelectedMediaVideo) {
            ivPreviewImage.setVisibility(View.GONE);
            pvPreviewVideo.setVisibility(View.VISIBLE);

            if (exoPlayer == null) {
                exoPlayer = new ExoPlayer.Builder(this).build();
                pvPreviewVideo.setPlayer(exoPlayer);
            }
            exoPlayer.setMediaItem(MediaItem.fromUri(selectedMediaUri));
            exoPlayer.prepare();
            exoPlayer.play();
        } else {
            pvPreviewVideo.setVisibility(View.GONE);
            ivPreviewImage.setVisibility(View.VISIBLE);
            if (exoPlayer != null) exoPlayer.stop();

            ivPreviewImage.setImageURI(selectedMediaUri);
        }
    }

    private void uploadToFirebase() {
        if (selectedMediaUri == null || currentUserData == null) return;

        btnUploadPost.setEnabled(false);
        btnUploadPost.setText("Uploading Media (Please wait)...");

        String fileName = UUID.randomUUID().toString();
        StorageReference fileRef = storageRef.child("posts/" + fileName);

        fileRef.putFile(selectedMediaUri).addOnSuccessListener(taskSnapshot -> {
            fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String downloadUrl = uri.toString();
                savePostToDatabase(downloadUrl);
            });
        }).addOnFailureListener(e -> {
            btnUploadPost.setEnabled(true);
            btnUploadPost.setText("Publish Post");
            Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void savePostToDatabase(String mediaUrl) {
        String postId = db.collection("posts").document().getId();
        String caption = etPostCaption.getText().toString().trim();

        Post newPost = new Post(
                postId, currentUserId, currentUserData.getFullName(),
                currentUserData.getProfileImageUrl(), mediaUrl,
                isSelectedMediaVideo, caption, 0, new Date()
        );

        db.collection("posts").document(postId).set(newPost).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Post Published!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void fetchCurrentUserProfile() {
        db.collection("users").document(currentUserId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                currentUserData = doc.toObject(User.class);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (exoPlayer != null) {
            exoPlayer.release();
        }
    }
}