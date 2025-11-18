package com.example.model;

import org.bson.types.ObjectId;

import java.util.Date;

public class Comment {
    private ObjectId id;
    private int postId;
    private String username;
    private String commentText;
    private Date commentedAt;

    public Comment() {
        this.id = new ObjectId();
        this.commentedAt = new Date();
    }

    public Comment(int postId, String username, String commentText) {
        this.id = new ObjectId();
        this.postId = postId;
        this.username = username;
        this.commentText = commentText;
        this.commentedAt = new Date();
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

    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }

    public Date getCommentedAt() {
        return commentedAt;
    }

    public void setCommentedAt(Date commentedAt) {
        this.commentedAt = commentedAt;
    }

    @Override
    public String toString() {
        return "\nComment{" +
                "id=" + id +
                ", postId=" + postId +
                ", username='" + username + '\'' +
                ", commentText='" + commentText + '\'' +
                ", commentedAt=" + commentedAt +
                '}';
    }
}