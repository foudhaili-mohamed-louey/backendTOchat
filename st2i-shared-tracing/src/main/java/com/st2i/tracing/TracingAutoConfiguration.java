package com.st2i.tracing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class TracingAutoConfiguration {

    @Value("${tracing.service-name:unknown-service}")
    private String serviceName;

    @Value("${tracing.service-url:http://traceability-service/intern/logData/traceability}")
    private String traceUrl;

    @Bean
    public WebClient.Builder tracingWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public TraceLogClient traceLogClient() {
        return new TraceLogClient(WebClient.builder(), traceUrl);
    }

    @Bean
    public TraceFilter traceFilter(TraceLogClient traceLogClient) {
        return new TraceFilter(traceLogClient, serviceName);
    }
}