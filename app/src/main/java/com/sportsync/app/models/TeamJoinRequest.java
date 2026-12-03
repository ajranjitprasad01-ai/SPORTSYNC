package com.sportsync.app.models;

public class TeamJoinRequest {
    private String requestId;
    private String teamId;
    private String teamName;
    private String userId;
    private String captainId;
    private String status; // "pending", "accepted", "rejected"

    public TeamJoinRequest() {} // Required for Firestore

    public TeamJoinRequest(String requestId, String teamId, String teamName, String userId, String captainId, String status) {
        this.requestId = requestId;
        this.teamId = teamId;
        this.teamName = teamName;
        this.userId = userId;
        this.captainId = captainId;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public String getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public String getUserId() { return userId; }
    public String getCaptainId() { return captainId; }

    public String getStatus() { return status; }
}