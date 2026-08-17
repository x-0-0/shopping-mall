package com.ecommerce;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordVerifyTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String testPassword = "123456";
        String dbHash = "$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2";
        
        boolean matches = encoder.matches(testPassword, dbHash);
        System.out.println("Password: " + testPassword);
        System.out.println("DB Hash: " + dbHash);
        System.out.println("Matches: " + matches);
        
        String newHash = encoder.encode(testPassword);
        System.out.println("New Hash: " + newHash);
        System.out.println("New Hash matches: " + encoder.matches(testPassword, newHash));
    }
}
