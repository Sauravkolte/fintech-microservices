package com.fintech.auth.service;

import com.fintech.auth.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * JwtService — Issues JWT access and refresh tokens.
 * This is the ONLY service that creates tokens.
 * The Gateway only validates them.
 */
@Slf4j
@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long accessExpiryMs;
    private final long refreshExpiryMs;
    private final String issuer;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiry-minutes:15}") long accessMinutes,
            @Value("${jwt.refresh-expiry-days:7}") long refreshDays,
            @Value("${jwt.issuer:fintech-auth-service}") String issuer) {
        this.secretKey = Keys.hmacShaKeyFor(
            secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiryMs = accessMinutes * 60 * 1000;
        this.refreshExpiryMs = refreshDays * 24 * 60 * 60 * 1000;
        this.issuer = issuer;
    }

    /**
     * Generates a short-lived access token (15 min).
     * Contains userId, email, and roles as claims.
     */
    public String generateAccessToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", user.getEmail());
        claims.put("roles", user.getRoles());
        claims.put("type", "access");

        return Jwts.builder()
                .claims(claims)
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(
                    System.currentTimeMillis() + accessExpiryMs))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Generates a long-lived refresh token (7 days).
     * Contains only userId — minimal claims for security.
     */
    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(
                    System.currentTimeMillis() + refreshExpiryMs))
                .claim("type", "refresh")
                .claim("jti", UUID.randomUUID().toString())
                .signWith(secretKey)
                .compact();
    }

    /**
     * Validates token and returns claims.
     */
    public Claims validateAndExtract(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extracts userId from token.
     */
    public String extractUserId(String token) {
        return validateAndExtract(token).getSubject();
    }

    public long getAccessExpiryMs() {
        return accessExpiryMs;
    }

    public long getRefreshExpiryMs() {
        return refreshExpiryMs;
    }
}