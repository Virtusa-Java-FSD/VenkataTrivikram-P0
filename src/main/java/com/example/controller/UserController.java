package com.example.controller;

import com.example.config.MongoDBConfig;
import com.example.dao.PostDao;
import com.example.model.Notification;
import com.example.model.User;
import com.example.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final FollowerService followerService;
    private final NotificationService notificationService;
    private final ResetPasswordService resetPasswordService;
    private final PostController postController;
    private final Scanner scanner;

    public UserController() {
        this.userService = new UserService();
        this.followerService = new FollowerService();
        this.notificationService = new NotificationService();
        this.resetPasswordService = new ResetPasswordService();
        this.postController = new PostController(new PostService(new PostDao(MongoDBConfig.getPostCollection())));
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        logger.info("UserController started.");
        while (true) {
            try {
                System.out.println("\nSOCIAL MEDIA APP");
                System.out.println("1. Register New User");
                System.out.println("2. Login User");
                System.out.println("3. Forgot Password");
                System.out.println("4. Exit");
                System.out.print("Choose an option: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1 -> registerUser();
                    case 2 -> loginUser();
                    case 3 -> forgotPasswordFlow();
                    case 4 -> {
                        logger.info("Exiting UserController.");
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option! Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                logger.warn("Invalid menu input.", e);
            }
        }
    }

    private void forgotPasswordFlow() {
        System.out.println("\nFORGOT PASSWORD");
        System.out.print("Enter your registered email: ");
        String email = scanner.nextLine().trim();

        boolean otpSent = resetPasswordService.requestPasswordReset(email);
        if (!otpSent) {
            System.out.println("Failed to send OTP. Check if the email exists.");
            return;
        }
        System.out.println("OTP sent to email. Please enter the OTP:");
        String otp = scanner.nextLine().trim();

        boolean verified = resetPasswordService.verifyOtp(email, otp);
        if (!verified) {
            System.out.println("Invalid or expired OTP.");
            return;
        }

        System.out.print("Enter your new password: ");
        String newPassword = scanner.nextLine().trim();

        boolean resetSuccessful = resetPasswordService.resetPassword(email, otp, newPassword);
        if (resetSuccessful) {
            System.out.println("Password reset successful! Please login with your new password.");
            logger.info("Password reset successful for email {}", email);
        } else {
            System.out.println("Failed to reset password. Please try again.");
            logger.warn("Password reset failed for email {}", email);
        }
    }

    private void registerUser() {
        System.out.println("\nREGISTER");
        System.out.print("Enter your full name: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Choose a username: @");
        String username = scanner.nextLine().trim();

        System.out.print("Create a password: ");
        String password = scanner.nextLine().trim();

        System.out.print("Confirm password: ");
        String confirmPassword = scanner.nextLine().trim();

        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match!");
            logger.warn("User registration failed due to password mismatch: username={}", username);
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(username);
        user.setPasswordHash(password);

        boolean success = userService.registerUser(user);
        if (success) {
            System.out.println("Account created successfully!");
            logger.info("User registered successfully: {}", username);
            userDashboard(user);
        } else {
            System.out.println("Registration failed (username/email may already exist).");
            logger.warn("User registration failed: username={}", username);
        }
    }

    private void loginUser() {
        System.out.println("\nLOGIN");
        System.out.print("Enter username or email: ");
        String usernameOrEmail = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        Optional<User> loggedInUser = userService.loginUser(usernameOrEmail, password);
        if (loggedInUser.isPresent()) {
            User user = loggedInUser.get();
            System.out.println("Welcome back, " + user.getFullName() + "!");
            logger.info("User logged in successfully: {}", usernameOrEmail);
            userDashboard(user);
        } else {
            System.out.println("Invalid username/email or password.");
            logger.warn("Login failed for username/email: {}", usernameOrEmail);
        }
    }

    private void userDashboard(User user) {
        logger.info("Entered dashboard for user: {}", user.getUsername());

        while (true) {
            try {
                System.out.println("\nUSER DASHBOARD - " + user.getUsername());
                System.out.println("1. View Profile");
                System.out.println("2. Update Profile");
                System.out.println("3. Follow a User");
                System.out.println("4. Unfollow a User");
                System.out.println("5. View Followers");
                System.out.println("6. View Following");
                System.out.println("7. View Notifications");
                System.out.println("8. View Posts");
                System.out.println("9. Logout");
                System.out.print("Choose an option: ");

                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> showProfile(user);
                    case 2 -> updateProfile(user);
                    case 3 -> followUser(user);
                    case 4 -> unfollowUser(user);
                    case 5 -> viewFollowers(user);
                    case 6 -> viewFollowing(user);
                    case 7 -> viewNotifications(user);
                    case 8 -> postController.start(user);
                    case 9 -> {
                        logger.info("User logged out: {}", user.getUsername());
                        System.out.println("Logged out successfully!");
                        return;
                    }
                    default -> System.out.println("Invalid option! Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                logger.warn("Invalid dashboard menu input.", e);
            }
        }
    }

    private void followUser(User user) {
        System.out.print("Enter username to follow: @");
        String toFollow = scanner.nextLine().trim();
        Optional<User> userToFollowOpt = userService.findByUsername(toFollow);
        if (userToFollowOpt.isEmpty()) {
            System.out.println("User not found.");
            return;
        }
        User userToFollow = userToFollowOpt.get();

        boolean notificationSent = notificationService.createFollowRequest(user.getUserId(), userToFollow.getUserId());

        if (notificationSent) {
            System.out.println("Follow request sent to " + toFollow);
            logger.info("User {} sent follow request to {}", user.getUsername(), toFollow);
        } else {
            System.out.println("Failed to send follow request or request already pending.");
            logger.warn("User {} failed to send follow request to {}", user.getUsername(), toFollow);
        }
    }

    private void viewNotifications(User user) {
        List<Notification> notifications = notificationService.getPendingRequestsForUser(user.getUserId());
        if (notifications.isEmpty()) {
            System.out.println("No pending notifications.");
            return;
        }

        System.out.println("\nYour Pending Notifications:");
        for (Notification notification : notifications) {
            System.out.printf("Notification ID: %d - %s\n", notification.getId(), notification.getMetadata());
        }

        System.out.print("Enter Notification ID to Respond or 0 to go back: ");
        String input = scanner.nextLine();
        int notificationId;
        try {
            notificationId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }
        if (notificationId == 0) {
            return;
        }

        System.out.println("1. Accept");
        System.out.println("2. Reject");
        System.out.print("Choose an option: ");
        String actionInput = scanner.nextLine();

        boolean result = false;
        switch (actionInput) {
            case "1" -> result = notificationService.acceptRequest(notificationId);
            case "2" -> result = notificationService.denyRequest(notificationId);
            default -> System.out.println("Invalid action selected.");
        }

        if (result) {
            System.out.println("Action performed successfully.");
        } else {
            System.out.println("Failed to perform action.");
        }
    }

    private void showProfile(User user) {
        System.out.println("---------------------");
        System.out.println("YOUR PROFILE");
        System.out.println("---------------------");
        System.out.println("User ID: " + user.getUserId());
        System.out.println("Full Name: " + user.getFullName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Username: @" + user.getUsername());
        System.out.println("Joined: " + user.getCreatedAt());

        int followerCount = followerService.getFollowerCount(user.getUserId());
        int followingCount = followerService.getFollowingCount(user.getUserId());
        System.out.println("Followers: " + followerCount + " | Following: " + followingCount);
    }

    private void updateProfile(User user) {
        while (true) {
            System.out.println("\nUPDATE PROFILE MENU");
            System.out.println("1. Update Full Name");
            System.out.println("2. Update Email");
            System.out.println("3. Update Username");
            System.out.println("4. Update Password");
            System.out.println("5. Back");
            System.out.print("Choose an option: ");

            int option;
            try {
                option = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                continue;
            }

            switch (option) {
                case 1 -> updateFullName(user);
                case 2 -> updateEmail(user);
                case 3 -> updateUsername(user);
                case 4 -> updatePassword(user);
                case 5 -> {
                    return;
                }
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private void updateFullName(User user) {
        System.out.print("Enter new full name: ");
        String newName = scanner.nextLine().trim();
        if (userService.updateFullName(user.getUserId(), newName)) {
            System.out.println("Full name updated!");
            user.setFullName(newName);
        } else {
            System.out.println("Update failed!");
        }
    }

    private void updateEmail(User user) {
        System.out.print("Enter new email: ");
        String newEmail = scanner.nextLine().trim();
        if (!userService.isValidEmail(newEmail)) {
            System.out.println("Invalid email format.");
            return;
        }
        if (userService.emailExists(newEmail)) {
            System.out.println("Email already exists!");
            return;
        }
        if (userService.updateEmail(user.getUserId(), newEmail)) {
            System.out.println("Email updated!");
            user.setEmail(newEmail);
        } else {
            System.out.println("Update failed!");
        }
    }

    private void updateUsername(User user) {
        System.out.print("Enter new username: @");
        String newUsername = scanner.nextLine().trim();
        if (userService.usernameExists(newUsername)) {
            System.out.println("Username already taken!");
            return;
        }
        if (userService.updateUsername(user.getUserId(), newUsername)) {
            System.out.println("Username updated!");
            user.setUsername(newUsername);
        } else {
            System.out.println("Update failed!");
        }
    }

    private void updatePassword(User user) {
        System.out.print("Enter new password: ");
        String newPassword = scanner.nextLine().trim();
        String hashed = userService.hashPassword(newPassword);
        if (userService.updatePassword(user.getUserId(), hashed)) {
            System.out.println("Password updated!");
        } else {
            System.out.println("Update failed!");
        }
    }

    private void unfollowUser(User user) {
        System.out.print("Enter username to unfollow: ");
        String toUnfollow = scanner.nextLine().trim();
        if (userService.unfollowUser(user.getUserId(), toUnfollow)) {
            System.out.println("You unfollowed " + toUnfollow);
            logger.info("User {} unfollowed {}", user.getUsername(), toUnfollow);
        } else {
            System.out.println("Failed to unfollow user.");
            logger.warn("User {} failed to unfollow {}", user.getUsername(), toUnfollow);
        }
    }

    private void viewFollowers(User user) {
        System.out.println("\nYour Followers:");
        List<User> followers = followerService.getFollowers(user.getUserId());
        if (followers.isEmpty()) {
            System.out.println("You have no followers yet.");
        } else {
            followers.forEach(f -> System.out.println(f.getUsername() + " (" + f.getFullName() + ")"));
        }
    }

    private void viewFollowing(User user) {
        System.out.println("\nYou are Following:");
        List<User> following = followerService.getFollowing(user.getUserId());
        if (following.isEmpty()) {
            System.out.println("You are not following anyone yet.");
        } else {
            following.forEach(f -> System.out.println(f.getUsername() + " (" + f.getFullName() + ")"));
        }
    }
}