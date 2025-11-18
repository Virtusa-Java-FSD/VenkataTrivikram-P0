package com.example.model;

import java.sql.Timestamp;

public class Follower {
    private int followerId;
    private int followingId;
    private Timestamp followedAt;

    public Follower() {
    }

    public Follower(int followerId, int followingId, Timestamp followedAt) {
        this.followerId = followerId;
        this.followingId = followingId;
        this.followedAt = followedAt;
    }

    public int getFollowerId() {
        return followerId;
    }

    public void setFollowerId(int followerId) {
        this.followerId = followerId;
    }

    public int getFollowingId() {
        return followingId;
    }

    public void setFollowingId(int followingId) {
        this.followingId = followingId;
    }

    public Timestamp getFollowedAt() {
        return followedAt;
    }

    public void setFollowedAt(Timestamp followedAt) {
        this.followedAt = followedAt;
    }

    @Override
    public String toString() {
        return "Follower{" +
                "followerId=" + followerId +
                ", followingId=" + followingId +
                ", followedAt=" + followedAt +
                '}';
    }
}