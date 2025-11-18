package com.example.dao;


import com.example.model.ResetPassword;

import java.util.Optional;

public interface ResetPasswordDaoImpl {
    boolean createResetPasswordRequest(ResetPassword resetPassword);

    Optional<ResetPassword> findByEmail(String email);

    boolean updateResetPasswordRequest(ResetPassword resetPassword);

    boolean deleteResetPasswordRequest(int id);
}