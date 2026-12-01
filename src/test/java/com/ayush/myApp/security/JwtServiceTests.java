package com.ayush.myApp.security;

import com.ayush.myApp.model.Role;
import com.ayush.myApp.model.User;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTests {

    private static final String SECRET = Base64.getEncoder().encodeToString(
            "security-test-secret-value-at-least-32-bytes".getBytes());

    @Test
    void generatesAndValidatesToken() {
        JwtService jwtService = new JwtService(SECRET, 60_000);
        User user = new User(1L, "inventoryuser", "user@example.com", "hashed-password", Role.USER, null);
        CustomUserDetails userDetails = new CustomUserDetails(user);

        String token = jwtService.generateToken(user);

        assertEquals("inventoryuser", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService jwtService = new JwtService(SECRET, -1);
        User user = new User(1L, "inventoryuser", "user@example.com", "hashed-password", Role.USER, null);

        String token = jwtService.generateToken(user);

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(token));
    }
}
