package com.cyberalcon.auth.security;

import com.cyberalcon.auth.login.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String TEST_SECRET =
            "abcdefghijklmnopqrstuvwxyz1234567890abcd";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(TEST_SECRET);

        try {
            var field = JwtUtil.class.getDeclaredField("expirationMs");
            field.setAccessible(true);
            field.set(jwtUtil, 60 * 60 * 1000L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldGenerateAndExtractUsername() {

        String token = jwtUtil.generateToken(
                "john",
                "ADMIN,USER",
                "INTERNAL",
                100L
        );

        String username = jwtUtil.extractUsername(token);

        assertThat(username).isEqualTo("john");
    }

    @Test
    void shouldExtractRolesCorrectly() {

        String token = jwtUtil.generateToken(
                "john",
                "ADMIN,USER",
                "INTERNAL",
                100L
        );

        String roles = jwtUtil.extractRoles(token);

        assertThat(roles).isEqualTo("ADMIN,USER");
    }

    @Test
    void shouldExtractClientIdCorrectly() {

        String token = jwtUtil.generateToken(
                "john",
                "ADMIN",
                "EXTERNAL",
                555L
        );

        Long clientId = jwtUtil.extractClientId(token);

        assertThat(clientId).isEqualTo(555L);
    }

    @Test
    void shouldBeValidWhenTokenNotExpired() {

        String token = jwtUtil.generateToken(
                "john",
                "ADMIN",
                "INTERNAL",
                1L
        );

        boolean valid = jwtUtil.isTokenValid(token);

        assertThat(valid).isTrue();
    }

    @Test
    void shouldBeInvalidWhenTokenIsTampered() {

        String token = jwtUtil.generateToken(
                "john",
                "ADMIN",
                "INTERNAL",
                1L
        );

        // Corrupt the token
        String invalidToken = token + "xyz";

        boolean valid = jwtUtil.isTokenValid(invalidToken);

        assertThat(valid).isFalse();
    }
}
