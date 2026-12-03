package com.sportsync.app.models;

import java.util.Date;

public class ChatMessage {
    private String senderId;
    private String message;
    private Date timestamp;

    public ChatMessage() {} // Required for Firestore

    public ChatMessage(String senderId, String message, Date timestamp) {
        this.senderId = senderId;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getSenderId() { return senderId; }
    public String getMessage() { return message; }
    public Date getTimestamp() { return timestamp; }
}