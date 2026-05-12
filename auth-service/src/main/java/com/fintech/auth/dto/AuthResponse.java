package com.fintech.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AuthResponse — Output for login and refresh endpoints.
 *
 * Returns:
 *  - accessToken  — short lived (15 min) JWT for API calls
 *  - refreshToken — long lived (7 days) for getting new access tokens
 *  - expiresIn    — seconds until access token expires
 *  - userId       — UUID of the logged in user
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private long expiresIn;
    private String userId;
    private String email;
    private String fullName;
}