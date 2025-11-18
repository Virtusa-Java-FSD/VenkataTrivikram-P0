package com.example.dao;

import com.example.config.DBConnection;
import com.example.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao implements UserDaoImpl {

    private static final Logger logger = LoggerFactory.getLogger(UserDao.class);

    @Override
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (username, full_name, email, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getFullName());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPasswordHash());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("User created successfully: {}", user.getUsername());
                return true;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            logger.warn("Duplicate username or email attempted: {}", user.getUsername());
        } catch (SQLException e) {
            logger.error("SQL error creating user: {}", e.getMessage(), e);
        }
        return false;
    }

    @Override
    public Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(extractUser(rs));
            }
        } catch (SQLException e) {
            logger.error("Error fetching user by ID: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(extractUser(rs));
            }
        } catch (SQLException e) {
            logger.error("Error fetching user by username: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(extractUser(rs));
            }
        } catch (SQLException e) {
            logger.error("Error fetching user by email: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsernameOrEmail(String input) {
        String sql = "SELECT * FROM users WHERE username = ? OR email = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, input);
            stmt.setString(2, input);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(extractUser(rs));
            } else {
                logger.warn("No user found with username/email: {}", input);
            }
        } catch (SQLException e) {
            logger.error("Error fetching user by username or email: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean updateFullName(int userId, String newFullName) {
        return updateField("UPDATE users SET full_name = ? WHERE user_id = ?", newFullName, userId, "Full Name");
    }

    @Override
    public boolean updateEmail(int userId, String newEmail) {
        return updateField("UPDATE users SET email = ? WHERE user_id = ?", newEmail, userId, "Email");
    }

    @Override
    public boolean updateUsername(int userId, String newUsername) {
        return updateField("UPDATE users SET username = ? WHERE user_id = ?", newUsername, userId, "Username");
    }

    @Override
    public boolean updatePassword(int userId, String newPasswordHash) {
        return updateField("UPDATE users SET password_hash = ? WHERE user_id = ?", newPasswordHash, userId, "Password");
    }

    @Override
    public boolean updatePasswordByEmail(String email, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE email = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newPasswordHash);
            stmt.setString(2, email);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating password by email: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("User deleted with ID: {}", id);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error deleting user: {}", e.getMessage(), e);
        }
        return false;
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public List<User> searchUsersByUsername(String keyword) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, username, full_name FROM users WHERE username LIKE ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                users.add(user);
            }
        } catch (SQLException e) {
            logger.error("Error searching users: {}", e.getMessage(), e);
        }
        return users;
    }

    @Override
    public Optional<Integer> getUserIdByUsername(String username) {
        String sql = "SELECT user_id FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(rs.getInt("user_id"));
            }
        } catch (SQLException e) {
            logger.error("Error finding user ID by username: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private boolean updateField(String sql, String newValue, int userId, String fieldName) {
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newValue);
            stmt.setInt(2, userId);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("{} updated successfully for user ID: {}", fieldName, userId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating {}: {}", fieldName, e.getMessage(), e);
        }
        return false;
    }

    private User extractUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getTimestamp("created_at")
        );
    }
}