package com.cyberalcon.auth.login.service;


import com.cyberalcon.exception.BusinessException;
import jakarta.validation.constraints.NotBlank;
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

    public void validatePasswordStrength(String password) {}
}

