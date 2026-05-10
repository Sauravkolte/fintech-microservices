package com.fintech.gateway.config;

import com.fintech.gateway.filter.AuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RouteConfig — Defines all routes for every microservice.
 *
 * Each route has:
 *  - Path: which URL pattern to match
 *  - URI: which service to forward to
 *  - Filters: auth, circuit breaker, headers
 */
@Configuration
@RequiredArgsConstructor
public class RouteConfig {

    private final AuthenticationFilter authenticationFilter;

    @Value("${services.auth-service.url:http://localhost:8081}")
    private String authServiceUrl;

    @Value("${services.account-service.url:http://localhost:8082}")
    private String accountServiceUrl;

    @Value("${services.transaction-service.url:http://localhost:8083}")
    private String transactionServiceUrl;

    @Value("${services.notification-service.url:http://localhost:8085}")
    private String notificationServiceUrl;

    @Value("${services.kyc-service.url:http://localhost:8086}")
    private String kycServiceUrl;

    @Value("${services.lending-service.url:http://localhost:8087}")
    private String lendingServiceUrl;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

            // ── AUTH SERVICE (public — no JWT required) ──
            .route("auth-service", r -> r
                .path("/v1/auth/**")
                .filters(f -> f
                    .addRequestHeader("X-Gateway-Source",
                            "api-gateway")
                    .circuitBreaker(cb -> cb
                        .setName("auth-cb")
                        .setFallbackUri("forward:/fallback/auth"))
                )
                .uri(authServiceUrl)
            )

            // ── ACCOUNT SERVICE (protected) ──────────────
            .route("account-service", r -> r
                .path("/v1/accounts/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                    .addRequestHeader("X-Gateway-Source",
                            "api-gateway")
                    .circuitBreaker(cb -> cb
                        .setName("account-cb")
                        .setFallbackUri(
                                "forward:/fallback/account"))
                )
                .uri(accountServiceUrl)
            )

            // ── TRANSACTION SERVICE (protected) ──────────
            .route("transaction-service", r -> r
                .path("/v1/transactions/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                    .addRequestHeader("X-Gateway-Source",
                            "api-gateway")
                    .circuitBreaker(cb -> cb
                        .setName("transaction-cb")
                        .setFallbackUri(
                                "forward:/fallback/transaction"))
                )
                .uri(transactionServiceUrl)
            )

            // ── NOTIFICATION SERVICE (protected) ─────────
            .route("notification-service", r -> r
                .path("/v1/notifications/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                    .circuitBreaker(cb -> cb
                        .setName("notification-cb")
                        .setFallbackUri(
                                "forward:/fallback/notification"))
                )
                .uri(notificationServiceUrl)
            )

            // ── KYC SERVICE (protected) ───────────────────
            .route("kyc-service", r -> r
                .path("/v1/kyc/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                    .circuitBreaker(cb -> cb
                        .setName("kyc-cb")
                        .setFallbackUri("forward:/fallback/kyc"))
                )
                .uri(kycServiceUrl)
            )

            // ── LENDING SERVICE (protected) ───────────────
            .route("lending-service", r -> r
                .path("/v1/loans/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                    .circuitBreaker(cb -> cb
                        .setName("lending-cb")
                        .setFallbackUri(
                                "forward:/fallback/lending"))
                )
                .uri(lendingServiceUrl)
            )

            .build();
    }
}