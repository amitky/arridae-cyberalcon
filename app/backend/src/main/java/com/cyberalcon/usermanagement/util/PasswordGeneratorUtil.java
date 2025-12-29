package com.cyberalcon.usermanagement.util;

import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;

@Slf4j
public final class PasswordGeneratorUtil {

    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
                    "abcdefghijklmnopqrstuvwxyz" +
                    "0123456789" +
                    "@#$%&*";

    private static final int DEFAULT_LENGTH = 10;

    private static final SecureRandom RANDOM = new SecureRandom();

    // Prevent instantiation
    private PasswordGeneratorUtil() {}

    public static String generate() {
        log.debug("Generating random temporary password");
        StringBuilder password = new StringBuilder(DEFAULT_LENGTH);

        for (int i = 0; i < DEFAULT_LENGTH; i++) {
            int index = RANDOM.nextInt(CHARACTERS.length());
            password.append(CHARACTERS.charAt(index));
        }

        log.debug("Password generated successfully");
        return password.toString();

    }
}

