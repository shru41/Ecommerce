package com.ecommerce.gateway;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    private static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/api/users/auth/",
            "/actuator"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        if (isOpenEndpoint(path)) {
            return chain.filter(exchange);
        }

        List<String> authHeaders = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION);
        if (authHeaders == null || authHeaders.isEmpty() || !authHeaders.get(0).startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeaders.get(0).substring(7);
        if (!jwtUtil.validateToken(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String username = jwtUtil.extractUsername(token);
        List<String> roles = jwtUtil.extractRoles(token);

        if (!isAuthorized(path, exchange.getRequest().getMethodValue(), roles)) {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Name", username)
                .header("X-User-Roles", String.join(",", roles))
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private boolean isOpenEndpoint(String path) {
        return OPEN_API_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    private boolean isAuthorized(String path, String method, List<String> roles) {
        boolean isAdmin = roles.contains("ADMIN") || roles.contains("SUPER_ADMIN");
        boolean isSuperAdmin = roles.contains("SUPER_ADMIN");

        // Product & inventory management - ADMIN or SUPER_ADMIN for write operations
        if ((path.startsWith("/api/products") || path.startsWith("/api/inventory"))
                && !method.equalsIgnoreCase("GET")) {
            return isAdmin;
        }

        // Category management via product-service category endpoints
        if (path.startsWith("/api/products/categories") && !method.equalsIgnoreCase("GET")) {
            return isAdmin || isSuperAdmin;
        }

        // User role management - SUPER_ADMIN only
        if (path.matches("^/api/users/\\d+/roles/.*")) {
            return isSuperAdmin;
        }

        // View all orders - SUPER_ADMIN only
        if (path.equals("/api/orders") && method.equalsIgnoreCase("GET")) {
            return isSuperAdmin;
        }

        // Cart and order creation - any authenticated user
        if (path.startsWith("/api/cart") || (path.startsWith("/api/orders") && method.equalsIgnoreCase("POST"))) {
            return true;
        }

        // Default: require authentication only (already validated)
        return true;
    }

    @Override
    public int getOrder() {
        // Run early in the filter chain
        return -1;
    }
}

