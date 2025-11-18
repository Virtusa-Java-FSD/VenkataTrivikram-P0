package com.example.service;


import com.example.dao.FollowerDao;
import com.example.dao.FollowerDaoImpl;
import com.example.dao.UserDao;
import com.example.model.Follower;
import com.example.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.util.List;

public class FollowerService {

    private static final Logger logger = LoggerFactory.getLogger(FollowerService.class);

    private final FollowerDaoImpl followerDao;
    private final UserDao userDao;

    public FollowerService() {
        this.followerDao = new FollowerDao();
        this.userDao = new UserDao();
    }

    public boolean followUser(int followerId, int followedId) {
        if (followerId == followedId) {
            logger.warn("User {} attempted to follow themselves.", followerId);
            return false;
        }
        Follower follower = new Follower(followerId, followedId, new Timestamp(System.currentTimeMillis()));
        return followerDao.followUser(follower);
    }

    public boolean unfollowUser(int followerId, int followedId) {
        return followerDao.unfollowUser(followerId, followedId);
    }

    public List<User> getFollowers(int userId) {
        return followerDao.getFollowers(userId);
    }

    public List<User> getFollowing(int userId) {
        return followerDao.getFollowing(userId);
    }

    public boolean isFollowing(int followerId, int followedId) {
        return followerDao.isFollowing(followerId, followedId);
    }

    public int getFollowerCount(int userId) {
        return followerDao.getFollowerCount(userId);
    }

    public int getFollowingCount(int userId) {
        return followerDao.getFollowingCount(userId);
    }
}