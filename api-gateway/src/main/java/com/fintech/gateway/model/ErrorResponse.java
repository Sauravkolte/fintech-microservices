package com.fintech.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ErrorResponse — Standard error format for all Gateway errors.
 *
 * Every error response from the Gateway looks like:
 * {
 *   "status": 401,
 *   "error": "Unauthorized",
 *   "message": "Token expired",
 *   "path": "/v1/accounts",
 *   "timestamp": "2026-05-09T10:00:00"
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private int status;
    private String error;
    private String message;
    private String path;
    private String correlationId;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}