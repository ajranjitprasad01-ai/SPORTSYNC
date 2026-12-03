package com.sportsync.app.models;
import java.util.List;
public class Team {
    private String teamId;
    private String teamName;
    private String sport;
    private String description;
    private String captainId;
    private int maxCapacity;
    // The variable
    private List<String> members;

    // The Getter (at the bottom of the file)
    public List<String> getMembers() {
        return members;
    }

    public Team() {} // Required for Firestore

    public Team(String teamId, String teamName, String sport, String description, String captainId, int maxCapacity) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.sport = sport;
        this.description = description;
        this.captainId = captainId;
        this.maxCapacity = maxCapacity;
    }

    public String getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public String getSport() { return sport; }
    public String getDescription() { return description; }
    public String getCaptainId() { return captainId; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getMaxPlayers() { return maxCapacity; }
}