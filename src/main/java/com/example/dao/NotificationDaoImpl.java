package com.example.dao;

import com.example.model.Notification;

import java.util.List;
import java.util.Optional;

public interface NotificationDaoImpl {
    boolean createNotification(Notification notification);

    List<Notification> getPendingNotificationsForUser(int userId);

    boolean updateNotificationStatus(int notificationId, String newStatus);

    Optional<Notification> findById(int id);

    boolean existsPendingFollowRequest(int fromUserId, int toUserId);
}