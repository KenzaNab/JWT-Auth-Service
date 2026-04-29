package com.kenza.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration}") private long expiration;

    private SecretKey key() { return Keys.hmacShaKeyFor(secret.getBytes()); }

    public String generate(String userId, String email) {
        return Jwts.builder().subject(userId).claim("email", email)
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key()).compact();
    }

    public boolean isValid(String token) {
        try { getClaims(token); return true; } catch (JwtException e) { return false; }
    }

    public String extractUserId(String token) { return getClaims(token).getSubject(); }
    public String extractEmail(String token) { return getClaims(token).get("email", String.class); }

    private Claims getClaims(String token) {
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
    }
}
