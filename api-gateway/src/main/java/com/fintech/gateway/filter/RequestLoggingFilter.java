package com.fintech.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * RequestLoggingFilter — Runs on EVERY request.
 *
 * What it does:
 *  - Generates unique X-Correlation-Id for every request
 *  - Logs method, path, IP on incoming request
 *  - Logs status code and time taken on response
 *  - Passes X-Correlation-Id to downstream services
 */
@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID = "X-Correlation-Id";
    private static final String START_TIME = "requestStartTime";

    @Override
    public int getOrder() {
        return -100; // Run before all other filters
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        // Generate correlation ID if not present
        String correlationId = request.getHeaders()
                .getFirst(CORRELATION_ID);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        final String finalCorrelationId = correlationId;

        // Record start time
        exchange.getAttributes().put(START_TIME,
                System.currentTimeMillis());

        // Log incoming request
        log.info("[{}] --> {} {} | IP: {}",
                finalCorrelationId,
                request.getMethod(),
                request.getURI().getPath(),
                getClientIp(request));

        // Inject correlation ID into forwarded request
        ServerHttpRequest modifiedRequest = request.mutate()
                .header(CORRELATION_ID, finalCorrelationId)
                .build();

        return chain.filter(
                exchange.mutate().request(modifiedRequest).build())
                .then(Mono.fromRunnable(() -> {

                    // Log outgoing response
                    ServerHttpResponse response = exchange.getResponse();
                    long start = (Long) exchange.getAttributes()
                            .getOrDefault(START_TIME,
                                    System.currentTimeMillis());
                    long duration = System.currentTimeMillis() - start;

                    // Add correlation ID to response headers
                    response.getHeaders().add(CORRELATION_ID,
                            finalCorrelationId);

                    int status = response.getStatusCode() != null
                            ? response.getStatusCode().value() : 0;

                    log.info("[{}] <-- {} {} | {}ms",
                            finalCorrelationId,
                            status,
                            request.getURI().getPath(),
                            duration);
                }));
    }

    private String getClientIp(ServerHttpRequest request) {
        String forwarded = request.getHeaders()
                .getFirst("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        if (request.getRemoteAddress() != null) {
            return request.getRemoteAddress()
                    .getAddress().getHostAddress();
        }
        return "unknown";
    }
}