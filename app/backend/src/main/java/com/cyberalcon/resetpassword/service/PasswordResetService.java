package com.cyberalcon.resetpassword.service;

public interface PasswordResetService {

    void initiatePasswordReset(Long userId);

    void resetPassword(String token, String oldPassword, String newPassword);
}
