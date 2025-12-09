package com.exchange;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
public class GeneratePasswordHash {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void generateCorrectHash() {
        String password = "password123";
        String hash = passwordEncoder.encode(password);

        System.out.println("Password: " + password);
        System.out.println("New Hash: " + hash);
        System.out.println("Verify new hash: " + passwordEncoder.matches(password, hash));

        // Test against the old hash
        String oldHash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36puK8lK";
        System.out.println("Verify against old hash: " + passwordEncoder.matches(password, oldHash));
    }
}