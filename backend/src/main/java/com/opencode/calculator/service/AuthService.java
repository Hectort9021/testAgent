package com.opencode.calculator.service;

import com.opencode.calculator.dto.AuthResponse;
import com.opencode.calculator.dto.LoginRequest;
import com.opencode.calculator.dto.RegisterRequest;
import com.opencode.calculator.dto.UserResponse;
import com.opencode.calculator.entity.AppUserEntity;
import com.opencode.calculator.entity.RoleEntity;
import com.opencode.calculator.repository.RoleRepository;
import com.opencode.calculator.repository.UserRepository;
import com.opencode.calculator.security.JwtService;
import java.time.Instant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        RoleEntity role = roleRepository.findByCode("USER")
                .orElseThrow(() -> new IllegalStateException("Default USER role is missing"));

        AppUserEntity user = new AppUserEntity(
                null,
                request.email().toLowerCase(),
                passwordEncoder.encode(request.password()),
                request.name(),
                request.username(),
                Instant.now(),
                Instant.now(),
                role);

        AppUserEntity saved = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(saved.getEmail(), saved.getRole().getCode()),
                "Bearer",
                toUserResponse(saved));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password()));

        AppUserEntity user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        return new AuthResponse(jwtService.generateToken(user.getEmail(), user.getRole().getCode()),
                "Bearer",
                toUserResponse(user));
    }

    private UserResponse toUserResponse(AppUserEntity user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getUsername(), user.getRole().getCode());
    }
}
