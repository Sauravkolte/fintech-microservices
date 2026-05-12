package com.fintech.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * API Gateway — Entry point for all incoming traffic.
 *
 * Responsibilities:
 *  - Route requests to correct microservice
 *  - Validate JWT tokens on protected routes
 *  - Rate limit per client (Redis token bucket)
 *  - Log every request with correlation ID
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}