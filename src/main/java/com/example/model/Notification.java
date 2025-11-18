package com.example.model;

import java.sql.Timestamp;

public class Notification {
    private int id;
    private int fromUserId;
    private int toUserId;
    private String type;
    private String status;
    private String metadata;
    private Timestamp createdAt;

    public Notification() {
    }

    public Notification(int id, int fromUserId, int toUserId, String type, String status, String metadata, Timestamp createdAt) {
        this.id = id;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.type = type;
        this.status = status;
        this.metadata = metadata;
        this.createdAt = createdAt;
    }

    public Notification(int fromUserId, int toUserId, String type, String status, String metadata) {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.type = type;
        this.status = status;
        this.metadata = metadata;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(int fromUserId) {
        this.fromUserId = fromUserId;
    }

    public int getToUserId() {
        return toUserId;
    }

    public void setToUserId(int toUserId) {
        this.toUserId = toUserId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", fromUserId=" + fromUserId +
                ", toUserId=" + toUserId +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                ", metadata='" + metadata + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}