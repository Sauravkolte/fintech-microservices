package com.fintech.auth.controller;

import com.fintech.auth.dto.AuthResponse;
import com.fintech.auth.dto.LoginRequest;
import com.fintech.auth.dto.RegisterRequest;
import com.fintech.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AuthController — REST endpoints for authentication.
 *
 * POST /v1/auth/register  — Create new user
 * POST /v1/auth/token     — Login and get JWT
 * POST /v1/auth/refresh   — Refresh access token
 * POST /v1/auth/logout    — Blacklist token
 */
@Slf4j
@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @RequestBody @Valid RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of("status", 201, "data", response,
                   "message", "User registered successfully"));
    }

    @PostMapping("/token")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody @Valid LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(
            Map.of("status", 200, "data", response,
                   "message", "Login successful"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(
            @RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest().body(
                Map.of("status", 400, "message", "refreshToken is required"));
        }
        AuthResponse response = authService.refresh(refreshToken);
        return ResponseEntity.ok(
            Map.of("status", 200, "data", response,
                   "message", "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authService.logout(token);
        }
        return ResponseEntity.ok(
            Map.of("status", 200, "message", "Logged out successfully"));
    }
}