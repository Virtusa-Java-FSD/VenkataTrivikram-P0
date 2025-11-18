package com.example.model;

import java.sql.Timestamp;

public class LoginActivity {

    private int loginId;
    private int userId;
    private Timestamp loginTime;
    private String status;

    public LoginActivity() {
    }

    public LoginActivity(int loginId, int userId, Timestamp loginTime, String status) {
        this.loginId = loginId;
        this.userId = userId;
        this.loginTime = loginTime;
        this.status = status;
    }

    public int getLoginId() {
        return loginId;
    }

    public void setLoginId(int loginId) {
        this.loginId = loginId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Timestamp loginTime) {
        this.loginTime = loginTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "LoginActivity{" +
                "loginId=" + loginId +
                ", userId=" + userId +
                ", status='" + status + '\'' +
                ", loginTime=" + loginTime +
                '}';
    }
}