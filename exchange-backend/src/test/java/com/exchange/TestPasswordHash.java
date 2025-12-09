package com.exchange;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
public class TestPasswordHash {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void testPasswordHash() {
        String password = "password123";
        String hash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK";

        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);
        System.out.println("Matches: " + passwordEncoder.matches(password, hash));

        // Also test with different variations
        String[] testPasswords = {"password123", "Password123", "password", "123456"};
        for (String testPwd : testPasswords) {
            System.out.println("Test '" + testPwd + "': " + passwordEncoder.matches(testPwd, hash));
        }
    }
}