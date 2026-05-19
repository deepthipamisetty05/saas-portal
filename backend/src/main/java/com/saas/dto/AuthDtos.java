package com.saas.dto;

import lombok.*;
import java.util.Set;

public class AuthDtos {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        private String email;
        private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RegisterRequest {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String tenantId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuthResponse {
        private String token;
        private String email;
        private String firstName;
        private String lastName;
        private String tenantId;
        private String tenantName;
        private Set<String> roles;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UserDto {
        private String id;
        private String email;
        private String firstName;
        private String lastName;
        private String tenantId;
        private Set<String> roles;
        private boolean active;
    }
}
