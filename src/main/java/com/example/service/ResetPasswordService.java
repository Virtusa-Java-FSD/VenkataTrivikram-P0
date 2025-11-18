package com.example.service;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import com.example.config.EmailConfig;
import com.example.dao.ResetPasswordDao;
import com.example.dao.ResetPasswordDaoImpl;
import com.example.model.ResetPassword;
import com.example.model.User;
import com.example.util.OTPUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.util.Optional;

public class ResetPasswordService {

    private static final Logger logger = LoggerFactory.getLogger(ResetPasswordService.class);
    private final ResetPasswordDaoImpl resetPasswordDao;
    private final UserService userService;

    private static final long OTP_EXPIRY_MILLIS = 5 * 60 * 1000;

    public boolean sendOtpEmail(String recipientEmail) {
        String otp = OTPUtil.generateOTP(6);
        long expiry = System.currentTimeMillis() + OTP_EXPIRY_MILLIS;
        ResetPassword resetPassword = new ResetPassword(recipientEmail, otp, expiry);
        boolean saved = resetPasswordDao.createResetPasswordRequest(resetPassword);
        if (!saved) {
            logger.warn("Failed to save OTP for email {}", recipientEmail);
            return false;
        }

        try {
            Session session = EmailConfig.getEmailSession();
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EmailConfig.getSenderEmail()));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Your Password Reset OTP");
            String emailContent = "Your One Time Password (OTP) for password reset is: " + otp +
                    "\n\nThis OTP is valid for 5 minutes.";
            message.setText(emailContent);

            Transport.send(message);
            logger.info("OTP email sent to {}", recipientEmail);
            return true;
        } catch (MessagingException e) {
            logger.error("Failed to send OTP email to {}: {}", recipientEmail, e.getMessage(), e);
            return false;
        }
    }

    public ResetPasswordService() {
        this.resetPasswordDao = new ResetPasswordDao();
        this.userService = new UserService();
    }

    public boolean requestPasswordReset(String email) {
        if (email == null || email.isBlank() || !userService.emailExists(email)) {
            logger.warn("Password reset requested for invalid or non-existing email: {}", email);
            return false;
        }
        String otp = OTPUtil.generateOTP(6);
        long expiry = System.currentTimeMillis() + OTP_EXPIRY_MILLIS;

        Optional<ResetPassword> existingOpt = resetPasswordDao.findByEmail(email);
        if (existingOpt.isPresent()) {
            ResetPassword existing = existingOpt.get();
            existing.setOtp(otp);
            existing.setExpiryTime(expiry);
            existing.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            return resetPasswordDao.updateResetPasswordRequest(existing);
        } else {
            ResetPassword resetPassword = new ResetPassword(email, otp, expiry);
            return resetPasswordDao.createResetPasswordRequest(resetPassword);
        }
    }

    public boolean verifyOtp(String email, String otp) {
        if (email == null || otp == null) return false;

        Optional<ResetPassword> opt = resetPasswordDao.findByEmail(email);
        if (opt.isEmpty()) return false;

        ResetPassword resetPassword = opt.get();
        if (resetPassword.isExpired()) {
            logger.warn("OTP expired for email {}", email);
            return false;
        }

        boolean verified = otp.equals(resetPassword.getOtp());
        logger.info("OTP verification for email {} result: {}", email, verified);
        return verified;
    }

    public boolean resetPassword(String email, String otp, String newPassword) {
        if (!verifyOtp(email, otp)) {
            logger.warn("Password reset failed due to invalid OTP for email {}", email);
            return false;
        }
        Optional<User> userOpt = userService.findByUsername(email);

        if (userOpt.isEmpty()) {
            logger.warn("Password reset failed - user not found for email {}", email);
            return false;
        }
        User user = userOpt.get();
        String hashed = userService.hashPassword(newPassword);
        boolean updated = userService.updatePassword(user.getUserId(), hashed);

        if (updated) {
            Optional<ResetPassword> tokenOpt = resetPasswordDao.findByEmail(email);
            tokenOpt.ifPresent(token -> resetPasswordDao.deleteResetPasswordRequest(token.getId()));

            logger.info("Password reset successful for email {}", email);
        } else {
            logger.warn("Password reset failed during password update for email {}", email);
        }

        return updated;
    }
}