package com.fintech.gateway.filter;

import com.fintech.gateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * AuthenticationFilter — Applied to all protected routes.
 *
 * What it does per request:
 *  1. Checks for Bearer token in Authorization header
 *  2. Validates token signature, expiry, issuer
 *  3. Injects X-User-Id and X-User-Roles headers
 *  4. Removes raw Authorization header
 *  5. Returns 401 if token is missing or invalid
 *
 * Public routes bypass this filter completely.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationFilter extends
        AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final JwtUtil jwtUtil;

    // These routes do NOT need a JWT token
    private static final List<String> PUBLIC_PATHS = List.of(
            "/v1/auth/token",
            "/v1/auth/refresh",
            "/v1/auth/register",
            "/actuator/health",
            "/actuator/info"
    );

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            // Skip auth for public routes
            if (isPublicPath(path)) {
                return chain.filter(exchange);
            }

            // Get Authorization header
            String authHeader = request.getHeaders()
                    .getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null
                    || !authHeader.startsWith("Bearer ")) {
                log.warn("Missing Authorization header: {}", path);
                return unauthorizedResponse(exchange,
                        "Authorization header required");
            }

            String token = authHeader.substring(7);

            // Validate token
            if (!jwtUtil.isValid(token)) {
                log.warn("Invalid token for path: {}", path);
                return unauthorizedResponse(exchange,
                        "Invalid or expired token");
            }

            // Extract claims and inject headers
            try {
                Claims claims = jwtUtil.validateAndExtract(token);
                String userId = claims.getSubject();
                List<String> roles = jwtUtil.extractRoles(claims);

                log.debug("Authenticated: userId={} path={}",
                        userId, path);

                // Inject user context into forwarded request
                ServerHttpRequest modifiedRequest = request.mutate()
                        .header("X-User-Id", userId)
                        .header("X-User-Roles",
                                String.join(",", roles))
                        .headers(h -> h.remove(
                                HttpHeaders.AUTHORIZATION))
                        .build();

                return chain.filter(
                        exchange.mutate()
                                .request(modifiedRequest)
                                .build());

            } catch (Exception e) {
                log.error("Token processing error: {}",
                        e.getMessage());
                return unauthorizedResponse(exchange,
                        "Token processing failed");
            }
        };
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorizedResponse(
            ServerWebExchange exchange, String message) {

        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(
                MediaType.APPLICATION_JSON);

        String body = """
                {
                    "status": 401,
                    "error": "Unauthorized",
                    "message": "%s"
                }
                """.formatted(message);

        var buffer = response.bufferFactory()
                .wrap(body.getBytes());
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Extend for per-route customization
    }
}