package com.st2i.traceabilitymicroservice.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TraceLogResponseDTO {

    private Long id;
    private String userId;
    private String username;
    private String serviceName;
    private String method;
    private String endpoint;
    private String ipAddress;
    private Integer statusCode;
    private String result;
    private Long latency;
    private LocalDateTime timestamp;
}