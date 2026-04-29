package com.kenza.auth.controller;

import com.kenza.auth.dto.AuthDto;
import com.kenza.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
@RequiredArgsConstructor @Tag(name = "Authentication")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register") @Operation(summary = "Register new user")
    public ResponseEntity<AuthDto.AuthResponse> register(@Valid @RequestBody AuthDto.RegisterRequest req) {
        return ResponseEntity.status(201).body(authService.register(req));
    }

    @PostMapping("/login") @Operation(summary = "Login, returns JWT + refresh token")
    public ResponseEntity<AuthDto.AuthResponse> login(@Valid @RequestBody AuthDto.LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/refresh") @Operation(summary = "Refresh access token")
    public ResponseEntity<AuthDto.AuthResponse> refresh(@Valid @RequestBody AuthDto.RefreshRequest req) {
        return ResponseEntity.ok(authService.refresh(req.getRefreshToken()));
    }

    @PostMapping("/logout") @Operation(summary = "Revoke all refresh tokens")
    public ResponseEntity<Void> logout(@RequestParam String userId) {
        authService.logout(userId); return ResponseEntity.noContent().build();
    }

    @GetMapping("/validate") @Operation(summary = "Validate a JWT token")
    public ResponseEntity<AuthDto.ValidateResponse> validate(@RequestParam String token) {
        return ResponseEntity.ok(authService.validate(token));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() { return ResponseEntity.ok("Auth Service is running"); }
}
