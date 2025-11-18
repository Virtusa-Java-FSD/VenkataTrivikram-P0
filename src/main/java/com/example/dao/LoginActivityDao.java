package com.example.dao;

import com.example.config.DBConnection;
import com.example.model.LoginActivity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LoginActivityDao implements LoginActivityDaoImpl {

    private static final Logger logger = LoggerFactory.getLogger(LoginActivityDao.class);

    @Override
    public boolean recordLoginActivity(LoginActivity activity) {
        String sql = "INSERT INTO login_activity (user_id, status, login_time) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, activity.getUserId());
            stmt.setString(2, activity.getStatus());
            stmt.setTimestamp(3, activity.getLoginTime());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Login activity recorded for user ID: {}", activity.getUserId());
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error recording login activity: {}", e.getMessage(), e);
        }

        return false;
    }
}