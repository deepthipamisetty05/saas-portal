package com.saas.controller;

import com.saas.dto.AuthDtos.*;
import com.saas.model.*;
import com.saas.repository.*;
import com.saas.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3001")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/auth/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .tenantId(user.getTenantId())
                .roles(user.getRoles().stream().map(Enum::name).collect(Collectors.toSet()))
                .active(user.isActive())
                .build());
    }

    // Tenant-scoped user listing — only accessible by TENANT_ADMIN or SUPER_ADMIN
    @GetMapping("/tenant/{tenantId}/users")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_TENANT_ADMIN')")
    public ResponseEntity<List<UserDto>> getTenantUsers(@PathVariable String tenantId,
                                                         @AuthenticationPrincipal User principal) {
        // Tenant admins can only see their own tenant's users
        String targetTenant = principal.getRoles().stream()
                .anyMatch(r -> r.name().equals("ROLE_SUPER_ADMIN"))
                ? tenantId : principal.getTenantId();

        List<UserDto> users = userRepository.findByTenantId(targetTenant).stream()
                .map(u -> UserDto.builder()
                        .id(u.getId())
                        .email(u.getEmail())
                        .firstName(u.getFirstName())
                        .lastName(u.getLastName())
                        .tenantId(u.getTenantId())
                        .roles(u.getRoles().stream().map(Enum::name).collect(Collectors.toSet()))
                        .active(u.isActive())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/admin/tenants")
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    public ResponseEntity<List<Tenant>> getAllTenants() {
        return ResponseEntity.ok(tenantRepository.findAll());
    }

    @PostMapping("/admin/tenants")
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    public ResponseEntity<Tenant> createTenant(@RequestBody Tenant tenant) {
        return ResponseEntity.ok(tenantRepository.save(tenant));
    }

    @PatchMapping("/admin/users/{userId}/role")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_TENANT_ADMIN')")
    public ResponseEntity<?> updateUserRole(@PathVariable String userId,
                                             @RequestBody Map<String, String> body) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        try {
            User.Role role = User.Role.valueOf(body.get("role"));
            user.getRoles().clear();
            user.getRoles().add(role);
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("message", "Role updated"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid role"));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("SaaS Portal is running");
    }
}
