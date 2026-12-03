package com.sportsync.app.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.sportsync.app.R;
import com.sportsync.app.adapters.MessageAdapter;
import com.sportsync.app.models.ChatMessage;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.zegocloud.uikit.prebuilt.call.ZegoUIKitPrebuiltCallService;
import com.zegocloud.uikit.prebuilt.call.invite.ZegoUIKitPrebuiltCallInvitationConfig;
import com.zegocloud.uikit.prebuilt.call.invite.widget.ZegoSendCallInvitationButton;
import com.zegocloud.uikit.service.defines.ZegoUIKitUser;
import java.util.Collections;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private EditText etMessageInput;
    private MessageAdapter adapter;
    private List<ChatMessage> messageList;

    private FirebaseFirestore db;
    private String currentUserId;
    private String otherUserId;
    private String chatRoomId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        db = FirebaseFirestore.getInstance();
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        otherUserId = getIntent().getStringExtra("OTHER_USER_ID");
        String otherUserName = getIntent().getStringExtra("OTHER_USER_NAME");

        TextView tvChatUserName = findViewById(R.id.tvChatUserName);
        tvChatUserName.setText(otherUserName != null ? otherUserName : "Chat");

        findViewById(R.id.ivBackFromChat).setOnClickListener(v -> finish());

        rvMessages = findViewById(R.id.rvMessages);
        etMessageInput = findViewById(R.id.etMessageInput);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Forces list to start at the bottom
        rvMessages.setLayoutManager(layoutManager);

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList);
        rvMessages.setAdapter(adapter);

        // Generate a unique room ID that is exactly the same for both users
        chatRoomId = getChatRoomId(currentUserId, otherUserId);

        findViewById(R.id.btnSendMsg).setOnClickListener(v -> sendMessage());

        listenForMessages();
        // --- ZEGOCLOUD CALLING ENGINE SETUP ---
        ZegoSendCallInvitationButton btnVoiceCall = findViewById(R.id.btnVoiceCall);
        ZegoSendCallInvitationButton btnVideoCall = findViewById(R.id.btnVideoCall);

        // Fetch your own name from Firestore to use as Caller ID
        db.collection("users").document(currentUserId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String myName = doc.getString("fullName");

                // 1. Initialize ZegoCloud
                long appID = 234364906;   // Replace with your AppID (Must end with 'L')
                String appSign = "e47b74b44e46520b03c5400225ef8bfa1553947e0a01f71b25ec82d5d1180bd9"; // Replace with your AppSign

                ZegoUIKitPrebuiltCallInvitationConfig config = new ZegoUIKitPrebuiltCallInvitationConfig();
                ZegoUIKitPrebuiltCallService.init(getApplication(), appID, appSign, currentUserId, myName, config);

                // 2. Configure the Voice Call Button
                btnVoiceCall.setIsVideoCall(false);
                btnVoiceCall.setResourceID("zego_uikit_call");
                btnVoiceCall.setInvitees(Collections.singletonList(new ZegoUIKitUser(otherUserId, otherUserName)));

                // 3. Configure the Video Call Button
                btnVideoCall.setIsVideoCall(true);
                btnVideoCall.setResourceID("zego_uikit_call");
                btnVideoCall.setInvitees(Collections.singletonList(new ZegoUIKitUser(otherUserId, otherUserName)));
            }
        });
    }

    private String getChatRoomId(String id1, String id2) {
        // Sorts alphabetically so user1_user2 is the same as user2_user1
        if (id1.compareTo(id2) < 0) return id1 + "_" + id2;
        else return id2 + "_" + id1;
    }

    private void sendMessage() {
        String text = etMessageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        ChatMessage message = new ChatMessage(currentUserId, text, new Date());

        db.collection("chats").document(chatRoomId).collection("messages").add(message)
                .addOnSuccessListener(doc -> etMessageInput.setText(""))
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to send", Toast.LENGTH_SHORT).show());
    }

    private void listenForMessages() {
        db.collection("chats").document(chatRoomId).collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    messageList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ChatMessage msg = doc.toObject(ChatMessage.class);
                        if (msg != null) messageList.add(msg);
                    }
                    adapter.notifyDataSetChanged();
                    if (messageList.size() > 0) {
                        rvMessages.scrollToPosition(messageList.size() - 1);
                    }
                });


    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Shut down the calling engine when exiting the chat
        ZegoUIKitPrebuiltCallService.unInit();
    }
}