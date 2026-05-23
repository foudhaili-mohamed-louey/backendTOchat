package com.st2i.tracing;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class TraceLogClient {

    private final WebClient webClient;

    public TraceLogClient(WebClient.Builder builder, String traceUrl) {
        this.webClient = builder.baseUrl(traceUrl).build();
    }

    public Mono<Void> sendLog(
            String userId,
            String username,
            String serviceName,
            String method,
            String endpoint,
            String ipAddress,
            Integer statusCode,
            String result,
            Long latency,
            String token) {

        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("username", username);
        body.put("serviceName", serviceName);
        body.put("method", method);
        body.put("endpoint", endpoint);
        body.put("ipAddress", ipAddress);
        body.put("statusCode", statusCode);
        body.put("result", result);
        body.put("latency", latency);
        body.put("timestamp", LocalDateTime.now()); // ✅ LocalDateTime object not String

        return webClient.post()
                .uri("")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers -> {
                    if (token != null) {
                        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
                    }
                })
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorResume(e -> {
                    log.warn("Failed to send trace log: {}", e.getMessage());
                    return Mono.empty();
                });
    }
}