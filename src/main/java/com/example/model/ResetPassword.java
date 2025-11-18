package com.example.model;

import java.sql.Timestamp;

public class ResetPassword {
    private int id;
    private String email;
    private String otp;
    private long expiryTime;
    private Timestamp createdAt;

    public ResetPassword() {
    }

    public ResetPassword(int id, String email, String otp, long expiryTime, Timestamp createdAt) {
        this.id = id;
        this.email = email;
        this.otp = otp;
        this.expiryTime = expiryTime;
        this.createdAt = createdAt;
    }

    public ResetPassword(String email, String otp, long expiryTime) {
        this.email = email;
        this.otp = otp;
        this.expiryTime = expiryTime;
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public long getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(long expiryTime) {
        this.expiryTime = expiryTime;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }

    @Override
    public String toString() {
        return "ResetPassword{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", otp='" + otp + '\'' +
                ", expiryTime=" + expiryTime +
                ", createdAt=" + createdAt +
                '}';
    }
}