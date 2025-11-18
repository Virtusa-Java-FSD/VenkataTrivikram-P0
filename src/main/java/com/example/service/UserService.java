package com.example.service;

import com.example.dao.FollowerDao;
import com.example.dao.UserDaoImpl;
import com.example.dao.UserDao;
import com.example.model.User;
import com.example.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class UserService implements UserServiceImpl {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDaoImpl userDao;
    private final FollowerDao followerDao;
    private final NotificationService notificationService;

    public UserService() {
        this.userDao = new UserDao();
        this.followerDao = new FollowerDao();
        this.notificationService = new NotificationService();
    }

    public UserService(UserDaoImpl userDao) {
        this.userDao = userDao;
        this.followerDao = new FollowerDao();
        this.notificationService = new NotificationService();
    }

    public boolean registerUser(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            logger.warn("Registration failed: Username is empty");
            return false;
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            logger.warn("Registration failed: Email is empty");
            return false;
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            logger.warn("Registration failed: Password is empty");
            return false;
        }
        if (userDao.existsByUsername(user.getUsername())) {
            logger.warn("Registration attempt failed: Username exists - {}", user.getUsername());
            return false;
        }
        if (userDao.existsByEmail(user.getEmail())) {
            logger.warn("Registration attempt failed: Email exists - {}", user.getEmail());
            return false;
        }
        user.setPasswordHash(PasswordUtil.hash(user.getPasswordHash()));
        boolean created = userDao.createUser(user);
        if (created) logger.info("User registered successfully: {}", user.getUsername());
        else logger.warn("User registration failed for username: {}", user.getUsername());
        return created;
    }

    public Optional<User> loginUser(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank() || password == null || password.isBlank()) {
            logger.warn("Login failed: empty username/email or password");
            return Optional.empty();
        }
        Optional<User> optUser = userDao.findByUsername(usernameOrEmail);
        if (optUser.isEmpty()) optUser = userDao.findByEmail(usernameOrEmail);

        if (optUser.isPresent()) {
            User user = optUser.get();
            if (PasswordUtil.verify(password, user.getPasswordHash())) {
                logger.info("Login successful for user: {}", usernameOrEmail);
                return Optional.of(user);
            }
            logger.warn("Login failed: invalid password for {}", usernameOrEmail);
        } else {
            logger.warn("Login failed: no user found for username/email {}", usernameOrEmail);
        }
        return Optional.empty();
    }

    public boolean updateFullName(int userId, String newFullName) {
        if (newFullName == null || newFullName.isBlank()) return false;
        return userDao.updateFullName(userId, newFullName);
    }

    public boolean updateEmail(int userId, String newEmail) {
        if (newEmail == null || newEmail.isBlank() || !isValidEmail(newEmail)) return false;
        if (emailExists(newEmail)) return false;
        return userDao.updateEmail(userId, newEmail);
    }

    public boolean updateUsername(int userId, String newUsername) {
        if (newUsername == null || newUsername.isBlank()) return false;
        if (usernameExists(newUsername)) return false;
        return userDao.updateUsername(userId, newUsername);
    }

    public boolean updatePassword(int userId, String hashedPassword) {
        if (hashedPassword == null || hashedPassword.isBlank()) return false;
        return userDao.updatePassword(userId, hashedPassword);
    }

    public boolean followUser(int followerUserId, String usernameToFollow) {
        Optional<User> opt = userDao.findByUsername(usernameToFollow);
        if (opt.isEmpty()) return false;
        return notificationService.createFollowRequest(followerUserId, opt.get().getUserId());
    }

    public boolean unfollowUser(int currentUserId, String usernameToUnfollow) {
        Optional<User> opt = userDao.findByUsername(usernameToUnfollow);
        if (opt.isEmpty()) return false;
        return followerDao.unfollowUser(currentUserId, opt.get().getUserId());
    }

    public List<String> getUserNotifications(int userId) {
        var notifList = notificationService.getPendingRequestsForUser(userId);
        return notifList.stream().map(n -> "ID:" + n.getId() + " - " + n.getMetadata()).toList();
    }

    public String hashPassword(String plainPassword) {
        return PasswordUtil.hash(plainPassword);
    }

    public boolean isValidEmail(String email) {
        if (email == null) return false;
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(regex, email);
    }

    public boolean emailExists(String email) {
        return userDao.existsByEmail(email);
    }

    public boolean usernameExists(String username) {
        return userDao.existsByUsername(username);
    }

    public Optional<User> findByUsername(String username) {
        return userDao.findByUsername(username);
    }
}