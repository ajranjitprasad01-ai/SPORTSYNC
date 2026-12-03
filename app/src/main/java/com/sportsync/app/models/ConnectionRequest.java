package com.sportsync.app.models;

public class ConnectionRequest {
    private String requestId;
    private String senderId;
    private String documentId;
    private String receiverId;
    private String status; // e.g., "pending", "accepted", "declined"

    public ConnectionRequest() {} // Required for Firestore

    public ConnectionRequest(String requestId, String senderId, String receiverId, String status) {
        this.requestId = requestId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public String getSenderId() { return senderId; }
    public String getReceiverId() { return receiverId; }
    public String getStatus() { return status; }
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}