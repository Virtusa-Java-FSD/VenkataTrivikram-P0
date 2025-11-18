package com.example.dao;


import com.example.config.DBConnection;
import com.example.model.Follower;
import com.example.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FollowerDao implements FollowerDaoImpl {

    private static final Logger logger = LoggerFactory.getLogger(FollowerDao.class);

    @Override
    public boolean followUser(Follower follower) {
        if (alreadyFollowing(follower.getFollowerId(), follower.getFollowingId())) {
            logger.warn("User {} is already following user {}", follower.getFollowerId(), follower.getFollowingId());
            return false;
        }
        String sql = "INSERT INTO followers (follower_id, following_id, followed_at) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, follower.getFollowerId());
            stmt.setInt(2, follower.getFollowingId());
            stmt.setTimestamp(3, follower.getFollowedAt());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("User {} followed user {}", follower.getFollowerId(), follower.getFollowingId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error following user {}: {}", follower.getFollowerId(), e.getMessage(), e);
        }
        return false;
    }

    @Override
    public boolean unfollowUser(int followerId, int followingId) {
        String sql = "DELETE FROM followers WHERE follower_id = ? AND following_id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, followerId);
            stmt.setInt(2, followingId);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("User {} unfollowed user {}", followerId, followingId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error unfollowing user {}: {}", followerId, e.getMessage(), e);
        }
        return false;
    }

    @Override
    public List<User> getFollowers(int userId) {
        List<User> followers = new ArrayList<>();
        String sql = """
                SELECT u.user_id, u.username, u.full_name
                FROM followers f
                JOIN users u ON f.follower_id = u.user_id
                WHERE f.following_id = ?;
                """;
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                followers.add(user);
            }
        } catch (SQLException e) {
            logger.error("Error fetching followers for user {}: {}", userId, e.getMessage(), e);
        }
        return followers;
    }

    @Override
    public List<User> getFollowing(int userId) {
        List<User> following = new ArrayList<>();
        String sql = """
                SELECT u.user_id, u.username, u.full_name
                FROM followers f
                JOIN users u ON f.following_id = u.user_id
                WHERE f.follower_id = ?;
                """;
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                following.add(user);
            }
        } catch (SQLException e) {
            logger.error("Error fetching following for user {}: {}", userId, e.getMessage(), e);
        }
        return following;
    }

    @Override
    public boolean isFollowing(int followerId, int followingId) {
        return alreadyFollowing(followerId, followingId);
    }

    @Override
    public boolean alreadyFollowing(int followerId, int followingId) {
        String sql = "SELECT COUNT(*) FROM followers WHERE follower_id = ? AND following_id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, followerId);
            stmt.setInt(2, followingId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking if user {} already follows user {}: {}", followerId, followingId, e.getMessage(), e);
        }
        return false;
    }

    @Override
    public int getFollowerCount(int userId) {
        String sql = "SELECT COUNT(*) FROM followers WHERE following_id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error fetching follower count for user {}: {}", userId, e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public int getFollowingCount(int userId) {
        String sql = "SELECT COUNT(*) FROM followers WHERE follower_id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error fetching following count for user {}: {}", userId, e.getMessage(), e);
        }
        return 0;
    }
}