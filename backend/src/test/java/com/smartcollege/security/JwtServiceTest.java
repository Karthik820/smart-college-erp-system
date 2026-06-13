package com.smartcollege.security;

import com.smartcollege.entity.Role;
import com.smartcollege.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure unit tests for JWT generation / extraction / validation.
 * No Spring context is started.
 */
class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // 256-bit Base64 secret (same family as the dev fallback key)
        ReflectionTestUtils.setField(jwtService, "secretKey",
                "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 900000L);

        user = new User();
        user.setEmail("jane@college.com");
        user.setName("Jane");
        user.setRole(Role.STUDENT);
    }

    @Test
    void generatedTokenContainsSubjectEmail() {
        String token = jwtService.generateToken(user);
        assertNotNull(token);
        assertEquals("jane@college.com", jwtService.extractUsername(token));
    }

    @Test
    void tokenIsValidForMatchingUser() {
        String token = jwtService.generateToken(user);
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void tokenIsInvalidForDifferentUser() {
        String token = jwtService.generateToken(user);
        User other = new User();
        other.setEmail("bob@college.com");
        other.setRole(Role.FACULTY);
        assertFalse(jwtService.isTokenValid(token, other));
    }

    @Test
    void expiredTokenIsNotValid() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L); // already expired
        String token = jwtService.generateToken(user);
        assertThrows(Exception.class, () -> jwtService.isTokenValid(token, user));
    }
}
