package com.st2i.gatewayserver.routes;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()

                .route("users-roles-service", r -> r
                        .path("/api/users/**",
                                "/api/roles/**",
                                "/api/permissions/**",
                                "/api/modules/**",
                                "/api/role-permissions/**",
                                "/api/rbac/**"
                        )
                        .uri("lb://users-roles-service"))

                .route("department-microservice", r -> r
                        .path("/api/departments/**",
                                "/api/department-users/**")
                        .uri("lb://department-microservice"))

                .route("traceability-microservice", r -> r
                        .path("/api/traces/**")
                        .uri("lb://traceability-microservice"))

                .route("projects-microservice", r -> r
                        .path("/api/projects/**",
                                "/api/project-roles/**",
                                "/api/role-categories/**",
                                "/api/teams/**")
                        .uri("lb://projects-microservice"))

                // ── Project microservice — internal endpoints — BLOCKED ───────
                // /internal/** is intentionally NOT routed through the gateway
                // This means external clients can never reach cleanup endpoints
                // They are only callable from inside the cluster (service-to-service)
                .route("block-internal", r -> r
                        .path("/internal/**")
                        .filters(f -> f.setStatus(403))
                        .uri("no://op"))

                .build();
    }
}