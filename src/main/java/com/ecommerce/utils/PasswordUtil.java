package com.ecommerce.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static String generateSalt() {
        return null;
    }

    public static String encryptPassword(String password, String salt) {
        return encoder.encode(password);
    }

    public static boolean verifyPassword(String rawPassword, String salt, String encryptedPassword) {
        return encoder.matches(rawPassword, encryptedPassword);
    }
}
