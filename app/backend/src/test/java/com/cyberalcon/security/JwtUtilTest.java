package com.cyberalcon.security;

import com.cyberalcon.auth.login.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    // Test config values (same format as application.properties)
    private final String SECRET =
            "cyber-alcon-secret-key-for-jwt-2025-XYZ123456789";

    private final long EXPIRATION_MS = 60000; // 1 minute

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET);

        // Manually inject expiration value (because @Value doesn't work in pure unit test)
        TestUtils.setField(jwtUtil, "expirationMs", EXPIRATION_MS);
    }

    @Test
    void shouldGenerateValidToken() {

        String token = jwtUtil.generateToken("admin", "ADMIN");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void shouldExtractUsernameFromToken() {

        String token = jwtUtil.generateToken("admin", "ADMIN");

        String username = jwtUtil.extractUsername(token);

        assertEquals("admin", username);
    }

    @Test
    void shouldExtractRolesFromToken() {

        String token = jwtUtil.generateToken("admin", "ADMIN");

        String roles = jwtUtil.extractRoles(token);

        assertEquals("ADMIN", roles);
    }

    @Test
    void shouldReturnTrueForValidToken() {

        String token = jwtUtil.generateToken("admin", "ADMIN");

        boolean isValid = jwtUtil.isTokenValid(token);

        assertTrue(isValid);
    }

    @Test
    void shouldReturnFalseForExpiredToken() throws InterruptedException {

        // Very short expiry (10ms)
        TestUtils.setField(jwtUtil, "expirationMs", 10);

        String token = jwtUtil.generateToken("admin", "ADMIN");

        Thread.sleep(20); // check : let token expire

        boolean isValid = jwtUtil.isTokenValid(token);

        assertFalse(isValid);
    }
}
