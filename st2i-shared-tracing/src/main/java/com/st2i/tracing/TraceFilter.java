package com.st2i.tracing;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Slf4j
public class TraceFilter implements GlobalFilter, Ordered {

    private final TraceLogClient traceLogClient;
    private final String serviceName;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String endpoint = request.getURI().getPath();

        if (endpoint.contains("/actuator")) {
            return chain.filter(exchange);
        }

        long startTime = System.currentTimeMillis();
        String ipAddress = getClientIp(request);
        String method = request.getMethod().name();

        return chain.filter(exchange)
                .doFinally(signal -> {
                    // ✅ Read the matched route ID after the filter chain executes
                    String resolvedService = serviceName;
                    Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
                    if (route != null) {
                        resolvedService = route.getId();
                    }

                    long latency = System.currentTimeMillis() - startTime;
                    ServerHttpResponse response = exchange.getResponse();
                    int statusCode = response.getStatusCode() != null
                            ? response.getStatusCode().value() : 0;
                    String result = (statusCode >= 200 && statusCode < 300) ? "SUCCESS" : "ERROR";

                    final String finalService = resolvedService;

                    TracingJwtUtils.getJwtFromContext()
                            .map(jwt -> {
                                String userId = jwt.getClaim("sub");
                                String username = jwt.getClaim("preferred_username");
                                return new String[]{
                                        userId != null ? userId : "anonymous",
                                        username != null ? username : "anonymous",
                                        jwt.getTokenValue()
                                };
                            })
                            .defaultIfEmpty(new String[]{"anonymous", "anonymous", null})
                            .flatMap(info -> traceLogClient.sendLog(
                                    info[0], info[1], finalService,
                                    method, endpoint, ipAddress,
                                    statusCode, result, latency, info[2]
                            ))
                            .subscribe();
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private String getClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddress() != null
                    ? request.getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
        }
        if (ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}