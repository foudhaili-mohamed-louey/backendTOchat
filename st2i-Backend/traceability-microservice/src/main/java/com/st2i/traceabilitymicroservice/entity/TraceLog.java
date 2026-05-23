package com.st2i.traceabilitymicroservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "trace_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TraceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "user_id")
    private String userId;

    @Column(name = "username")
    private String username;


    @Column(name = "service_name")
    private String serviceName;


    @Column(name = "method")
    private String method;


    @Column(name = "endpoint", length = 500)
    private String endpoint;


    @Column(name = "ip_address")
    private String ipAddress;


    @Column(name = "status_code")
    private Integer statusCode;


    @Column(name = "result")
    private String result;


    @Column(name = "latency")
    private Long latency;


    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }
}