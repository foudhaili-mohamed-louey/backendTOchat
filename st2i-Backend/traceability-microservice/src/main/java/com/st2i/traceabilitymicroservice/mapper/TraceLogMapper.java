package com.st2i.traceabilitymicroservice.mapper;

import com.st2i.traceabilitymicroservice.dto.TraceLogRequestDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogResponseDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogPageResponseDTO;
import com.st2i.traceabilitymicroservice.entity.TraceLog;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TraceLogMapper {

    // TraceLogRequestDTO → TraceLog entity
    public TraceLog toEntity(TraceLogRequestDTO dto) {
        if (dto == null) return null;

        return TraceLog.builder()
                .userId(dto.getUserId())
                .username(dto.getUsername())
                .serviceName(dto.getServiceName())
                .method(dto.getMethod())
                .endpoint(dto.getEndpoint())
                .ipAddress(dto.getIpAddress())
                .statusCode(dto.getStatusCode())
                .result(dto.getResult())
                .latency(dto.getLatency())
                .timestamp(dto.getTimestamp() != null
                        ? dto.getTimestamp()
                        : LocalDateTime.now())
                .build();
    }

    // TraceLog entity → TraceLogResponseDTO
    public TraceLogResponseDTO toDTO(TraceLog entity) {
        if (entity == null) return null;

        return TraceLogResponseDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .username(entity.getUsername())
                .serviceName(entity.getServiceName())
                .method(entity.getMethod())
                .endpoint(entity.getEndpoint())
                .ipAddress(entity.getIpAddress())
                .statusCode(entity.getStatusCode())
                .result(entity.getResult())
                .latency(entity.getLatency())
                .timestamp(entity.getTimestamp())
                .build();
    }

    // Page<TraceLog> → TraceLogPageResponseDTO
    public TraceLogPageResponseDTO toPageDTO(Page<TraceLog> page) {
        return TraceLogPageResponseDTO.builder()
                .content(page.getContent()
                        .stream()
                        .map(this::toDTO)
                        .toList())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .first(page.isFirst())
                .last(page.isLast())
                .pageSize(page.getSize())
                .build();
    }
}