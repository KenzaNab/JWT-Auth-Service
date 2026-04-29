package com.kenza.auth.service;

import com.kenza.auth.dto.AuthDto;
import com.kenza.auth.model.RefreshToken;
import com.kenza.auth.model.User;
import com.kenza.auth.repository.RefreshTokenRepository;
import com.kenza.auth.repository.UserRepository;
import com.kenza.auth.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${jwt.refresh-expiration}") private long refreshExpiration;

    public AuthDto.AuthResponse register(AuthDto.RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw new RuntimeException("Email already in use.");
        User user = User.builder().name(req.getName()).email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword())).roles(Set.of("ROLE_USER")).build();
        return buildResponse(userRepository.save(user));
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials."));
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials.");
        return buildResponse(user);
    }

    @Transactional
    public AuthDto.AuthResponse refresh(String token) {
        RefreshToken rt = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token."));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Refresh token expired or revoked.");
        rt.setRevoked(true);
        refreshTokenRepository.save(rt);
        return buildResponse(rt.getUser());
    }

    @Transactional
    public void logout(String userId) { refreshTokenRepository.deleteByUserId(userId); }

    public AuthDto.ValidateResponse validate(String token) {
        if (!jwtService.isValid(token))
            return AuthDto.ValidateResponse.builder().valid(false).build();
        return AuthDto.ValidateResponse.builder().valid(true)
                .userId(jwtService.extractUserId(token))
                .email(jwtService.extractEmail(token)).build();
    }

    private AuthDto.AuthResponse buildResponse(User user) {
        String accessToken = jwtService.generate(user.getId(), user.getEmail());
        RefreshToken rt = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshExpiration / 1000))
                .build();
        refreshTokenRepository.save(rt);
        return AuthDto.AuthResponse.builder()
                .accessToken(accessToken).refreshToken(rt.getToken()).tokenType("Bearer")
                .user(AuthDto.UserInfo.builder().id(user.getId()).name(user.getName())
                        .email(user.getEmail()).roles(user.getRoles()).build()).build();
    }
}
