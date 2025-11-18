package com.example.dao;



import com.example.model.Follower;
import com.example.model.User;

import java.util.List;

public interface FollowerDaoImpl {
    boolean followUser(Follower follower);

    boolean unfollowUser(int followerId, int followedId);

    List<User> getFollowers(int userId);

    List<User> getFollowing(int userId);

    boolean isFollowing(int followerId, int followedId);

    boolean alreadyFollowing(int followerId, int followingId);

    int getFollowerCount(int userId);

    int getFollowingCount(int userId);
}