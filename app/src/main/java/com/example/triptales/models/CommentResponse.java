package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;

public class CommentResponse {

    @SerializedName("id")
    private Long id;

    @SerializedName("tripId")
    private Long tripId;

    @SerializedName("userId")
    private Long userId;

    @SerializedName("authorName")
    private String authorName;

    @SerializedName("authorAvatar")
    private String authorAvatar;

    @SerializedName("content")
    private String content;

    @SerializedName("createdAt")
    private String createdAt;

    public CommentResponse() {}

    public CommentResponse(Long id, Long tripId, Long userId, String authorName, String authorAvatar, String content, String createdAt) {
        this.id = id;
        this.tripId = tripId;
        this.userId = userId;
        this.authorName = authorName;
        this.authorAvatar = authorAvatar;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTripId() {
        return tripId;
    }

    public void setTripId(Long tripId) {
        this.tripId = tripId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getAuthorName() {
        return authorName != null ? authorName : "Travel Enthusiast";
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorAvatar() {
        return authorAvatar;
    }

    public void setAuthorAvatar(String authorAvatar) {
        this.authorAvatar = authorAvatar;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
