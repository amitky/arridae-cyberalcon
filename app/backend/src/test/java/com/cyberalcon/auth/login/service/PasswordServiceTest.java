package com.cyberalcon.auth.login.service;

import com.cyberalcon.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final PasswordService passwordService = new PasswordService(encoder);

    @Test
    void shouldHashPasswordSuccessfully() {

        String raw = "MyStrong@123";
        String hashed = passwordService.hashPassword(raw);

        assertNotNull(hashed);
        assertNotEquals(raw, hashed);
    }

    @Test
    void shouldAcceptStrongPassword() {

        String strongPassword = "StrongPass@123";

        assertDoesNotThrow(() ->
                passwordService.validatePasswordStrength(strongPassword)
        );
    }

    @Test
    void shouldFailWhenPasswordTooShort() {

        String weak = "Abc@123";

        assertThrows(BusinessException.class, () ->
                passwordService.validatePasswordStrength(weak)
        );
    }

    @Test
    void shouldFailWhenMissingUppercase() {

        String weak = "weakpass@123";

        assertThrows(BusinessException.class, () ->
                passwordService.validatePasswordStrength(weak)
        );
    }

    @Test
    void shouldFailWhenMissingSpecialCharacter() {

        String weak = "WeakPass12345";

        assertThrows(BusinessException.class, () ->
                passwordService.validatePasswordStrength(weak)
        );
    }
}
