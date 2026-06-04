package com.smartcollege.service;

import com.smartcollege.dto.AuthRequest;
import com.smartcollege.dto.AuthResponse;
import com.smartcollege.dto.RegisterRequest;
import com.smartcollege.dto.RefreshTokenRequest;
import com.smartcollege.entity.RefreshToken;
import com.smartcollege.entity.User;
import com.smartcollege.exception.AccountLockedException;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.repository.RefreshTokenRepository;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository repository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditLogService auditLogService;

    @Value("${jwt.refresh-expiration}")
    private long jwtRefreshExpiration;

    public AuthService(UserRepository repository, 
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder, 
                       JwtService jwtService, 
                       AuthenticationManager authenticationManager,
                       AuditLogService auditLogService) {
        this.repository = repository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        repository.save(user);
        String jwtToken = jwtService.generateToken(user);
        String refreshToken = createRefreshToken(user);

        auditLogService.log(user.getEmail(), "USER_REGISTERED", "Registered user with role " + user.getRole(), null);

        return new AuthResponse(jwtToken, refreshToken, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    @Transactional
    public AuthResponse authenticate(AuthRequest request) {
        User user = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        // Check account lock
        if (!user.isAccountNonLocked()) {
            if (user.getLockTime() != null && user.getLockTime().plusMinutes(15).isBefore(LocalDateTime.now())) {
                // Unlock
                user.setAccountNonLocked(true);
                user.setFailedLoginAttempts(0);
                user.setLockTime(null);
                repository.save(user);
            } else {
                auditLogService.log(request.getEmail(), "LOGIN_LOCKED", "Failed login attempt on locked account", null);
                throw new AccountLockedException("Account is locked due to multiple failed attempts. Try again later.");
            }
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (org.springframework.security.core.AuthenticationException e) {
            int failed = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(failed);
            if (failed >= 5) {
                user.setAccountNonLocked(false);
                user.setLockTime(LocalDateTime.now());
                auditLogService.log(request.getEmail(), "ACCOUNT_LOCKED", "Account locked due to 5 consecutive failed login attempts", null);
            } else {
                auditLogService.log(request.getEmail(), "LOGIN_FAILED", "Failed login attempt " + failed + "/5", null);
            }
            repository.save(user);
            throw new BadRequestException("Invalid email or password");
        }

        // Reset locking stats on success
        user.setFailedLoginAttempts(0);
        user.setAccountNonLocked(true);
        user.setLockTime(null);
        repository.save(user);

        String jwtToken = jwtService.generateToken(user);
        String refreshToken = createRefreshToken(user);

        auditLogService.log(user.getEmail(), "LOGIN_SUCCESS", "Successfully logged in", null);

        return new AuthResponse(jwtToken, refreshToken, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    @Transactional
    public String createRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusMillis(jwtRefreshExpiration));
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    @Transactional
    public AuthResponse refreshAccessToken(RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();
        return refreshTokenRepository.findByToken(requestRefreshToken)
                .map(this::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtService.generateToken(user);
                    return new AuthResponse(token, requestRefreshToken, user.getId(), user.getName(), user.getEmail(), user.getRole());
                })
                .orElseThrow(() -> new BadRequestException("Refresh token is not registered in database!"));
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new BadRequestException("Refresh token is expired. Please perform a new login.");
        }
        return token;
    }

    @Transactional
    public void logout(String email) {
        repository.findByEmail(email).ifPresent(user -> {
            refreshTokenRepository.deleteByUser(user);
            auditLogService.log(email, "LOGOUT_SUCCESS", "Successfully logged out", null);
        });
    }
}
