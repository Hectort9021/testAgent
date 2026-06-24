package com.opencode.calculator.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.opencode.calculator.config.JwtProperties;
import com.opencode.calculator.dto.AuthResponse;
import com.opencode.calculator.dto.LoginRequest;
import com.opencode.calculator.dto.RegisterRequest;
import com.opencode.calculator.entity.AppUserEntity;
import com.opencode.calculator.entity.RoleEntity;
import com.opencode.calculator.repository.RoleRepository;
import com.opencode.calculator.repository.UserRepository;
import com.opencode.calculator.security.JwtService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;

    private final JwtService jwtService = new JwtService(new JwtProperties("base64:Q2FsY3VsYXRvclNlY3JldEtleUNhbGN1bGF0b3JTZWNyZXRLZXk=", 120, "opencode-calculator"));

    private AuthService authService() {
        return new AuthService(userRepository, roleRepository, passwordEncoder, jwtService, authenticationManager);
    }

    @Test
    void registerHashesPasswordAndReturnsToken() {
        RoleEntity role = new RoleEntity(null, "User", "USER", null, null, null, null);
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(roleRepository.findByCode("USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> {
            AppUserEntity user = invocation.getArgument(0);
            return new AppUserEntity(java.util.UUID.randomUUID(), user.getEmail(), user.getPasswordHash(), user.getName(), user.getUsername(), Instant.now(), Instant.now(), role);
        });

        AuthResponse response = authService().register(new RegisterRequest("user@example.com", "password123", "User", "user"));

        assertThat(response.token()).isNotBlank();
        assertThat(response.user().email()).isEqualTo("user@example.com");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService().register(new RegisterRequest("user@example.com", "password123", "User", "user")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");
    }
}
