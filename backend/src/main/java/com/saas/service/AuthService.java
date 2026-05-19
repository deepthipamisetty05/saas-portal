package com.saas.service;

import com.saas.dto.AuthDtos.*;
import com.saas.model.*;
import com.saas.repository.*;
import com.saas.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .tenantId(request.getTenantId())
                .roles(Set.of(User.Role.ROLE_USER))
                .build();

        userRepository.save(user);
        log.info("New user registered: {} for tenant: {}", user.getEmail(), tenant.getName());

        String rolesStr = user.getRoles().stream().map(Enum::name).collect(Collectors.joining(","));
        String token = jwtService.generateToken(user.getEmail(), user.getTenantId(), rolesStr);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .tenantId(user.getTenantId())
                .tenantName(tenant.getName())
                .roles(user.getRoles().stream().map(Enum::name).collect(Collectors.toSet()))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!user.isActive()) throw new RuntimeException("Account is inactive");
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        Tenant tenant = tenantRepository.findById(user.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String rolesStr = user.getRoles().stream().map(Enum::name).collect(Collectors.joining(","));
        String token = jwtService.generateToken(user.getEmail(), user.getTenantId(), rolesStr);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .tenantId(user.getTenantId())
                .tenantName(tenant.getName())
                .roles(user.getRoles().stream().map(Enum::name).collect(Collectors.toSet()))
                .build();
    }
}
