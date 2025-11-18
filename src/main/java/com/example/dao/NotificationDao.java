package com.example.dao;


import com.example.config.DBConnection;
import com.example.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NotificationDao implements NotificationDaoImpl {

    private static final Logger logger = LoggerFactory.getLogger(NotificationDao.class);

    @Override
    public boolean createNotification(Notification notification) {
        String sql = "INSERT INTO notifications (from_user_id, to_user_id, type, status, metadata, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, notification.getFromUserId());
            stmt.setInt(2, notification.getToUserId());
            stmt.setString(3, notification.getType());
            stmt.setString(4, notification.getStatus());
            stmt.setString(5, notification.getMetadata());
            stmt.setTimestamp(6, notification.getCreatedAt());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Notification created from user {} to user {}", notification.getFromUserId(), notification.getToUserId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating notification: {}", e.getMessage(), e);
        }
        return false;
    }

    @Override
    public List<Notification> getPendingNotificationsForUser(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE to_user_id = ? AND status = 'PENDING' AND type = 'FOLLOW_REQUEST'";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Notification n = extractNotification(rs);
                notifications.add(n);
            }
        } catch (SQLException e) {
            logger.error("Error fetching pending notifications for user {}: {}", userId, e.getMessage(), e);
        }
        return notifications;
    }

    @Override
    public boolean updateNotificationStatus(int notificationId, String newStatus) {
        String sql = "UPDATE notifications SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, notificationId);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Notification {} status updated to {}", notificationId, newStatus);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating notification status: {}", e.getMessage(), e);
        }
        return false;
    }

    @Override
    public Optional<Notification> findById(int id) {
        String sql = "SELECT * FROM notifications WHERE id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(extractNotification(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding notification by id {}: {}", id, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean existsPendingFollowRequest(int fromUserId, int toUserId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE from_user_id = ? AND to_user_id = ? " +
                "AND type = 'FOLLOW_REQUEST' AND status = 'PENDING'";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fromUserId);
            stmt.setInt(2, toUserId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking pending follow request from {} to {}: {}", fromUserId, toUserId, e.getMessage(), e);
        }
        return false;
    }

    private Notification extractNotification(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setFromUserId(rs.getInt("from_user_id"));
        n.setToUserId(rs.getInt("to_user_id"));
        n.setType(rs.getString("type"));
        n.setStatus(rs.getString("status"));
        n.setMetadata(rs.getString("metadata"));
        n.setCreatedAt(rs.getTimestamp("created_at"));
        return n;
    }
}