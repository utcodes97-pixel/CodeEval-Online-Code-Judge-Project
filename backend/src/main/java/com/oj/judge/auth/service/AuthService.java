package com.oj.judge.auth.service;

import com.oj.judge.auth.dto.*;
import com.oj.judge.auth.entity.PasswordResetToken;
import com.oj.judge.auth.entity.RefreshToken;
import com.oj.judge.auth.repository.PasswordResetTokenRepository;
import com.oj.judge.auth.repository.RefreshTokenRepository;
import com.oj.judge.common.exception.ConflictException;
import com.oj.judge.common.exception.UnauthorizedException;
import com.oj.judge.security.JwtProperties;
import com.oj.judge.security.JwtService;
import com.oj.judge.user.entity.Role;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Handles registration, login, token refresh/rotation, logout and password reset.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered");
        }
        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.USER)
                .build();
        user = userRepository.save(user);
        log.info("New user registered: {}", user.getUsername());
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository
                .findByUsernameOrEmail(request.usernameOrEmail(), request.usernameOrEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new UnauthorizedException("Account is disabled");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenValue = request.refreshToken();
        if (!jwtService.isTokenValid(tokenValue)) {
            throw new UnauthorizedException("Refresh token is invalid or expired");
        }
        RefreshToken stored = refreshTokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new UnauthorizedException("Refresh token not recognized"));
        if (!stored.isActive()) {
            // Reuse of a revoked token -> revoke the whole family as a precaution.
            refreshTokenRepository.revokeAllForUser(stored.getUserId());
            throw new UnauthorizedException("Refresh token has been revoked");
        }
        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User no longer exists"));

        // Rotate: revoke the used token and issue a fresh pair.
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        return issueTokens(user);
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken()).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Transactional
    public String createPasswordResetToken(ForgotPasswordRequest request) {
        // Do not reveal whether the email exists (avoids user enumeration).
        return userRepository.findByEmail(request.email())
                .map(user -> {
                    PasswordResetToken prt = PasswordResetToken.builder()
                            .userId(user.getId())
                            .token(UUID.randomUUID().toString())
                            .expiresAt(Instant.now().plusSeconds(3600))
                            .build();
                    passwordResetTokenRepository.save(prt);
                    log.info("Password reset requested for user {}", user.getUsername());
                    return prt.getToken();
                })
                .orElse(null);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken prt = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new UnauthorizedException("Invalid password reset token"));
        if (!prt.isValid()) {
            throw new UnauthorizedException("Password reset token is expired or already used");
        }
        User user = userRepository.findById(prt.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User no longer exists"));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        prt.setUsed(true);
        passwordResetTokenRepository.save(prt);
        // Invalidate all existing sessions after a password change.
        refreshTokenRepository.revokeAllForUser(user.getId());
    }

    private AuthResponse issueTokens(User user) {
        String access = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getRole().name());
        String refresh = jwtService.generateRefreshToken(user.getId());
        RefreshToken refreshToken = RefreshToken.builder()
                .userId(user.getId())
                .token(refresh)
                .expiresAt(Instant.now().plusMillis(jwtService.getRefreshExpirationMs()))
                .build();
        refreshTokenRepository.save(refreshToken);

        AuthResponse.UserSummary summary = new AuthResponse.UserSummary(
                user.getId(), user.getUsername(), user.getEmail(), user.getRole().name(), user.getRating());
        return new AuthResponse(access, refresh, "Bearer", jwtProperties.accessExpirationMs(), summary);
    }
}
