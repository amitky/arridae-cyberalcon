package com.cyberalcon.auth.login.service;


import com.cyberalcon.exception.BusinessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {

    private final PasswordEncoder encoder;

    public PasswordService(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    public String hashPassword(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    public void validatePasswordStrength(String password) {
        if (password.length() < 12 ||
                !password.matches(".*[A-Z].*") ||
                !password.matches(".*[a-z].*") ||
                !password.matches(".*\\d.*") ||
                !password.matches(".*[@#$%^&+=!()*_\\-].*")) {

            throw new BusinessException(
                    "Password must be at least 12 characters long and include upper, lower, number and special character"
            );
        }

    }
}

