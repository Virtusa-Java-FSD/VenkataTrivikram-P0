package com.example.model;

import org.bson.types.ObjectId;

import java.util.Date;

public class Like {
    private ObjectId id;
    private int postId;
    private String username;
    private Date likedAt;

    public Like() {
        this.id = new ObjectId();
        this.likedAt = new Date();
    }

    public Like(int postId, String username) {
        this.id = new ObjectId();
        this.postId = postId;
        this.username = username;
        this.likedAt = new Date();
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Date getLikedAt() {
        return likedAt;
    }

    public void setLikedAt(Date likedAt) {
        this.likedAt = likedAt;
    }

    @Override
    public String toString() {
        return "\nLike{" +
                "id=" + id +
                ", postId=" + postId +
                ", username='" + username + '\'' +
                ", likedAt=" + likedAt +
                '}';
    }
}