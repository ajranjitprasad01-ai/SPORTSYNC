package com.sportsync.app.models;

public class Match {
    private String matchId;
    private String matchName;
    private String sport;
    private String date;
    private String time;
    private String venue;
    private int maxPlayers;
    private String organizerId;

    public Match() {} // Required for Firestore

    public Match(String matchId, String matchName, String sport, String date, String time, String venue, int maxPlayers, String organizerId) {
        this.matchId = matchId;
        this.matchName = matchName;
        this.sport = sport;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.maxPlayers = maxPlayers;
        this.organizerId = organizerId;
    }

    // Getters
    public String getMatchId() { return matchId; }
    public String getMatchName() { return matchName; }
    public String getSport() { return sport; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getVenue() { return venue; }
    public int getMaxPlayers() { return maxPlayers; }
    public String getOrganizerId() { return organizerId; }
}