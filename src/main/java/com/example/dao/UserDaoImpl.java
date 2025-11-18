package com.example.dao;

import com.example.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDaoImpl {
    boolean createUser(User user);

    Optional<User> findById(int id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String input);

    boolean updateFullName(int userId, String newFullName);

    boolean updateEmail(int userId, String newEmail);

    boolean updateUsername(int userId, String newUsername);

    boolean updatePassword(int userId, String newPasswordHash);

    boolean updatePasswordByEmail(String email, String newPasswordHash);

    boolean deleteUser(int id);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> searchUsersByUsername(String keyword);

    Optional<Integer> getUserIdByUsername(String username);
}