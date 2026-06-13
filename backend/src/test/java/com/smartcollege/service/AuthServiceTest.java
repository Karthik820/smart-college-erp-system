package com.smartcollege.service;

import com.smartcollege.dto.AuthRequest;
import com.smartcollege.dto.AuthResponse;
import com.smartcollege.dto.RegisterRequest;
import com.smartcollege.entity.Role;
import com.smartcollege.entity.User;
import com.smartcollege.exception.AccountLockedException;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.repository.RefreshTokenRepository;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private AuditLogService auditLogService;

    @InjectMocks private AuthService authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "jwtRefreshExpiration", 604800000L);
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.findByEmail("dup@college.com")).thenReturn(Optional.of(new User()));
        RegisterRequest req = new RegisterRequest("Dup", "dup@college.com", "pw", Role.STUDENT);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> authService.register(req));
        assertTrue(ex.getMessage().toLowerCase().contains("already exists"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerCreatesUserAndReturnsTokens() {
        when(userRepository.findByEmail("new@college.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pw")).thenReturn("hashed");
        when(jwtService.generateToken(any(User.class))).thenReturn("access-token");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RegisterRequest req = new RegisterRequest("New", "new@college.com", "pw", Role.FACULTY);
        AuthResponse resp = authService.register(req);

        assertEquals("access-token", resp.getToken());
        assertNotNull(resp.getRefreshToken());
        assertEquals("new@college.com", resp.getEmail());
        assertEquals(Role.FACULTY, resp.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void authenticateThrowsWhenAccountRecentlyLocked() {
        User locked = new User();
        locked.setEmail("locked@college.com");
        locked.setAccountNonLocked(false);
        locked.setLockTime(LocalDateTime.now()); // locked just now -> still within 15 min window
        when(userRepository.findByEmail("locked@college.com")).thenReturn(Optional.of(locked));

        AuthRequest req = new AuthRequest("locked@college.com", "pw");
        assertThrows(AccountLockedException.class, () -> authService.authenticate(req));
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void authenticateRejectsUnknownEmail() {
        when(userRepository.findByEmail("ghost@college.com")).thenReturn(Optional.empty());
        AuthRequest req = new AuthRequest("ghost@college.com", "pw");
        assertThrows(BadRequestException.class, () -> authService.authenticate(req));
    }
}
