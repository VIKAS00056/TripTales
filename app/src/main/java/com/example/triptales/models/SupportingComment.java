package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class SupportingComment implements Serializable {

    @SerializedName("id")
    private Long id;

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

    @SerializedName("relativeDate")
    private String relativeDate;

    public SupportingComment() {}

    public SupportingComment(Long id, Long userId, String authorName, String authorAvatar, String content, String createdAt, String relativeDate) {
        this.id = id;
        this.userId = userId;
        this.authorName = authorName;
        this.authorAvatar = authorAvatar;
        this.content = content;
        this.createdAt = createdAt;
        this.relativeDate = relativeDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getRelativeDate() {
        if (relativeDate != null && !relativeDate.isEmpty()) {
            return relativeDate;
        }
        if (createdAt != null && !createdAt.isEmpty()) {
            return createdAt;
        }
        return "Recently";
    }

    public void setRelativeDate(String relativeDate) {
        this.relativeDate = relativeDate;
    }
}
