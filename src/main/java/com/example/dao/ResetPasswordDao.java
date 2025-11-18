package com.example.dao;


import com.example.config.DBConnection;
import com.example.model.ResetPassword;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Optional;

public class ResetPasswordDao implements ResetPasswordDaoImpl {

    private static final Logger logger = LoggerFactory.getLogger(ResetPasswordDao.class);

    @Override
    public boolean createResetPasswordRequest(ResetPassword resetPassword) {
        String sql = "INSERT INTO reset_password (email, otp, expiry_time, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, resetPassword.getEmail());
            stmt.setString(2, resetPassword.getOtp());
            stmt.setLong(3, resetPassword.getExpiryTime());
            stmt.setTimestamp(4, resetPassword.getCreatedAt());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    resetPassword.setId(keys.getInt(1));
                }
                logger.info("Created reset password request for email {}", resetPassword.getEmail());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating reset password request: {}", e.getMessage(), e);
        }
        return false;
    }

    @Override
    public Optional<ResetPassword> findByEmail(String email) {
        String sql = "SELECT * FROM reset_password WHERE email = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                ResetPassword rp = extractResetPassword(rs);
                return Optional.of(rp);
            }
        } catch (SQLException e) {
            logger.error("Error fetching reset password by email {}: {}", email, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean updateResetPasswordRequest(ResetPassword resetPassword) {
        String sql = "UPDATE reset_password SET otp = ?, expiry_time = ?, created_at = ? WHERE id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, resetPassword.getOtp());
            stmt.setLong(2, resetPassword.getExpiryTime());
            stmt.setTimestamp(3, resetPassword.getCreatedAt());
            stmt.setInt(4, resetPassword.getId());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Updated reset password request id {}", resetPassword.getId());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating reset password id {}: {}", resetPassword.getId(), e.getMessage(), e);
        }
        return false;
    }

    @Override
    public boolean deleteResetPasswordRequest(int id) {
        String sql = "DELETE FROM reset_password WHERE id = ?";
        try (Connection conn = DBConnection.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Deleted reset password request id {}", id);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error deleting reset password id {}: {}", id, e.getMessage(), e);
        }
        return false;
    }

    private ResetPassword extractResetPassword(ResultSet rs) throws SQLException {
        return new ResetPassword(
                rs.getInt("id"),
                rs.getString("email"),
                rs.getString("otp"),
                rs.getLong("expiry_time"),
                rs.getTimestamp("created_at")
        );
    }
}