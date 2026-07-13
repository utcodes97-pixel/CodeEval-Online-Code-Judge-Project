package com.oj.judge.auth;

import com.oj.judge.auth.dto.AuthResponse;
import com.oj.judge.auth.dto.LoginRequest;
import com.oj.judge.auth.dto.SignupRequest;
import com.oj.judge.auth.repository.PasswordResetTokenRepository;
import com.oj.judge.auth.repository.RefreshTokenRepository;
import com.oj.judge.auth.service.AuthService;
import com.oj.judge.common.exception.ConflictException;
import com.oj.judge.security.JwtProperties;
import com.oj.judge.security.JwtService;
import com.oj.judge.user.entity.Role;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;

    AuthService authService;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties("c2VjcmV0LWtleS0xMjM0NTY3ODkw", 900000, 604800000, "online-judge");
        authService = new AuthService(userRepository, refreshTokenRepository,
                passwordResetTokenRepository, passwordEncoder, jwtService, props);
    }

    @Test
    void signupCreatesUserAndReturnsTokens() {
        SignupRequest request = new SignupRequest("alice", "alice@example.com", "Passw0rd", "Alice");
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Passw0rd")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtService.generateAccessToken(1L, "alice", "USER")).thenReturn("access");
        when(jwtService.generateRefreshToken(1L)).thenReturn("refresh");
        when(jwtService.getRefreshExpirationMs()).thenReturn(604800000L);

        AuthResponse response = authService.signup(request);

        assertThat(response.accessToken()).isEqualTo("access");
        assertThat(response.refreshToken()).isEqualTo("refresh");
        assertThat(response.user().username()).isEqualTo("alice");
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void signupRejectsDuplicateUsername() {
        when(userRepository.existsByUsername("bob")).thenReturn(true);
        SignupRequest request = new SignupRequest("bob", "bob@example.com", "Passw0rd", null);
        assertThatThrownBy(() -> authService.signup(request))
                .isInstanceOf(ConflictException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginWithWrongPasswordThrows() {
        User user = User.builder().id(2L).username("carol").email("c@e.com")
                .passwordHash("HASH").role(Role.USER).enabled(true).rating(1500).build();
        when(userRepository.findByUsernameOrEmail("carol", "carol")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("bad", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("carol", "bad")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void loginSuccessIssuesTokens() {
        User user = User.builder().id(3L).username("dan").email("d@e.com")
                .passwordHash("HASH").role(Role.USER).enabled(true).rating(1600).build();
        when(userRepository.findByUsernameOrEmail("dan", "dan")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Passw0rd", "HASH")).thenReturn(true);
        when(jwtService.generateAccessToken(3L, "dan", "USER")).thenReturn("access");
        when(jwtService.generateRefreshToken(3L)).thenReturn("refresh");
        when(jwtService.getRefreshExpirationMs()).thenReturn(604800000L);

        AuthResponse response = authService.login(new LoginRequest("dan", "Passw0rd"));
        assertThat(response.user().rating()).isEqualTo(1600);
        verify(refreshTokenRepository).save(any());
    }
}
