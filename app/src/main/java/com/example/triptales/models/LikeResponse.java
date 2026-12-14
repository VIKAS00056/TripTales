package com.example.triptales.models;

import com.google.gson.annotations.SerializedName;

public class LikeResponse {

    @SerializedName("liked")
    private boolean liked;

    @SerializedName("likesCount")
    private int likesCount;

    public LikeResponse() {}

    public boolean isLiked() {
        return liked;
    }

    public int getLikesCount() {
        return likesCount;
    }
}
