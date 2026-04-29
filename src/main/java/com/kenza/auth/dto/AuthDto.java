package com.kenza.auth.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.Set;

public class AuthDto {
    @Data public static class RegisterRequest {
        @NotBlank private String name;
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 6) private String password;
    }
    @Data public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }
    @Data public static class RefreshRequest {
        @NotBlank private String refreshToken;
    }
    @Data @lombok.Builder @lombok.NoArgsConstructor @lombok.AllArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;
        private UserInfo user;
    }
    @Data @lombok.Builder @lombok.NoArgsConstructor @lombok.AllArgsConstructor
    public static class UserInfo {
        private String id;
        private String name;
        private String email;
        private Set<String> roles;
    }
    @Data @lombok.Builder @lombok.NoArgsConstructor @lombok.AllArgsConstructor
    public static class ValidateResponse {
        private boolean valid;
        private String userId;
        private String email;
    }
}
