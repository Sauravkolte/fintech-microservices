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

            // ── AUTH SERVICE (public) ─────────────────────
            .route("auth-service", r -> r
                .path("/v1/auth/**")
                .filters(f -> f
                    .addRequestHeader("X-Gateway-Source", "api-gateway")
                )
                .uri(authServiceUrl)
            )

            // ── ACCOUNT SERVICE (protected) ───────────────
            .route("account-service", r -> r
                .path("/v1/accounts/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                    .addRequestHeader("X-Gateway-Source", "api-gateway")
                )
                .uri(accountServiceUrl)
            )

            // ── TRANSACTION SERVICE (protected) ───────────
            .route("transaction-service", r -> r
                .path("/v1/transactions/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                    .addRequestHeader("X-Gateway-Source", "api-gateway")
                )
                .uri(transactionServiceUrl)
            )

            // ── NOTIFICATION SERVICE (protected) ──────────
            .route("notification-service", r -> r
                .path("/v1/notifications/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                )
                .uri(notificationServiceUrl)
            )

            // ── KYC SERVICE (protected) ───────────────────
            .route("kyc-service", r -> r
                .path("/v1/kyc/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                )
                .uri(kycServiceUrl)
            )

            // ── LENDING SERVICE (protected) ───────────────
            .route("lending-service", r -> r
                .path("/v1/loans/**")
                .filters(f -> f
                    .filter(authenticationFilter.apply(
                            new AuthenticationFilter.Config()))
                )
                .uri(lendingServiceUrl)
            )

            .build();
    }
}