package com.sportsync.app.models;

import java.util.Date;

public class Post {
    private String postId;
    private String userId;
    private String userName;
    private String userProfileUrl;
    private String mediaUrl;
    private boolean isVideo;
    private String caption;
    private int likesCount;
    private Date timestamp;

    public Post() {} // Required for Firestore

    public Post(String postId, String userId, String userName, String userProfileUrl, String mediaUrl, boolean isVideo, String caption, int likesCount, Date timestamp) {
        this.postId = postId;
        this.userId = userId;
        this.userName = userName;
        this.userProfileUrl = userProfileUrl;
        this.mediaUrl = mediaUrl;
        this.isVideo = isVideo;
        this.caption = caption;
        this.likesCount = likesCount;
        this.timestamp = timestamp;
    }

    // Getters
    public String getPostId() { return postId; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getUserProfileUrl() { return userProfileUrl; }
    public String getMediaUrl() { return mediaUrl; }
    public boolean isVideo() { return isVideo; }
    public String getCaption() { return caption; }
    public int getLikesCount() { return likesCount; }
    public Date getTimestamp() { return timestamp; }
}