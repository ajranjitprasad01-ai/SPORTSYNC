package com.sportsync.app.models;

public class User {
    private String userId;
    private String email;
    private String fullName;
    private String city;
    private String preferredSport;
    private String skillLevel;
    private String profileImageUrl; // NEW FIELD

    public User() {}

    public User(String userId, String email, String fullName, String city, String preferredSport, String skillLevel) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.city = city;
        this.preferredSport = preferredSport;
        this.skillLevel = skillLevel;
        this.profileImageUrl = ""; // Default empty
    }

    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getCity() { return city; }
    public String getPreferredSport() { return preferredSport; }
    public String getSkillLevel() { return skillLevel; }
    public String getProfileImageUrl() { return profileImageUrl; } // NEW GETTER
    public void setFullName(String fullName) { this.fullName = fullName; }
}