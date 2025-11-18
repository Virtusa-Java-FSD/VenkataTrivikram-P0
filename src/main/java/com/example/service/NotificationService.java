package com.example.service;


import com.example.dao.FollowerDao;
import com.example.dao.NotificationDao;
import com.example.dao.NotificationDaoImpl;
import com.example.model.Follower;
import com.example.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationDaoImpl notificationDao;
    private final FollowerDao followerDao;

    // Constructor for easier testing and DI
    public NotificationService(NotificationDaoImpl notificationDao, FollowerDao followerDao) {
        this.notificationDao = notificationDao;
        this.followerDao = followerDao;
    }

    public NotificationService() {
        this.notificationDao = new NotificationDao();
        this.followerDao = new FollowerDao();
    }

    public boolean createFollowRequest(int fromUserId, int toUserId) {
        if (fromUserId == toUserId) {
            logger.warn("User {} cannot follow themselves", fromUserId);
            return false;
        }
        if (notificationDao.existsPendingFollowRequest(fromUserId, toUserId)) {
            logger.warn("Follow request already pending from user {} to user {}", fromUserId, toUserId);
            return false;
        }
        Notification notification = new Notification();
        notification.setFromUserId(fromUserId);
        notification.setToUserId(toUserId);
        notification.setType("FOLLOW_REQUEST");
        notification.setStatus("PENDING");
        notification.setMetadata("User " + fromUserId + " wants to follow you");
        notification.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        boolean created = notificationDao.createNotification(notification);

        if (created) {
            logger.info("Follow request notification created from user {} to user {}", fromUserId, toUserId);
        } else {
            logger.warn("Failed to create follow request notification from user {} to user {}", fromUserId, toUserId);
        }

        return created;
    }

    public List<Notification> getPendingRequestsForUser(int userId) {
        return notificationDao.getPendingNotificationsForUser(userId);
    }

    public boolean acceptRequest(int notificationId) {
        Optional<Notification> opt = notificationDao.findById(notificationId);
        if (opt.isEmpty()) {
            logger.warn("Notification id {} not found for accept", notificationId);
            return false;
        }
        Notification notification = opt.get();
        if (!"PENDING".equalsIgnoreCase(notification.getStatus()) || !"FOLLOW_REQUEST".equals(notification.getType())) {
            logger.warn("Notification id {} not pending follow request", notificationId);
            return false;
        }
        // Create follow entry
        Follower follower = new Follower(notification.getFromUserId(), notification.getToUserId(), new Timestamp(System.currentTimeMillis()));
        boolean followCreated = followerDao.followUser(follower);
        if (!followCreated) {
            logger.warn("Failed to create follower entry for notification {}", notificationId);
            return false;
        }
        // Update notification status to accepted
        boolean statusUpdated = notificationDao.updateNotificationStatus(notificationId, "ACCEPTED");
        if (statusUpdated) {
            logger.info("Follow request accepted, notification id {}", notificationId);
        }
        return statusUpdated;
    }

    public boolean denyRequest(int notificationId) {
        Optional<Notification> opt = notificationDao.findById(notificationId);
        if (opt.isEmpty()) {
            logger.warn("Notification id {} not found for deny", notificationId);
            return false;
        }
        Notification notification = opt.get();
        if (!"PENDING".equalsIgnoreCase(notification.getStatus()) || !"FOLLOW_REQUEST".equals(notification.getType())) {
            logger.warn("Notification id {} not pending follow request", notificationId);
            return false;
        }
        boolean statusUpdated = notificationDao.updateNotificationStatus(notificationId, "DENIED");
        if (statusUpdated) {
            logger.info("Follow request denied, notification id {}", notificationId);
        }
        return statusUpdated;
    }
}