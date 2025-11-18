package com.example.service;

import com.example.model.User;

import java.util.Optional;

public interface UserServiceImpl {

    boolean registerUser(User user);

    Optional<User> loginUser(String usernameOrEmail, String password);
}