package com.ecommerce;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = encoder.encode("123456");
        System.out.println("Password hash for '123456': " + password);
        
        boolean matches = encoder.matches("123456", password);
        System.out.println("Matches: " + matches);
    }
}
