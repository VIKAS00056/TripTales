package com.triptales.backend.dto;

public class LikeResponse {
    private boolean liked;
    private int likesCount;

    public LikeResponse() {}

    public LikeResponse(boolean liked, int likesCount) {
        this.liked = liked;
        this.likesCount = likesCount;
    }

    public boolean isLiked() {
        return liked;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }

    public int getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(int likesCount) {
        this.likesCount = likesCount;
    }
}
