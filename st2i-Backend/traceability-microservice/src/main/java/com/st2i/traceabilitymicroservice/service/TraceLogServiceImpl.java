package com.st2i.traceabilitymicroservice.service;

import com.st2i.traceabilitymicroservice.dto.TraceLogPageResponseDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogRequestDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogSearchDTO;
import com.st2i.traceabilitymicroservice.entity.TraceLog;
import com.st2i.traceabilitymicroservice.mapper.TraceLogMapper;
import com.st2i.traceabilitymicroservice.repository.TraceLogRepository;
import com.st2i.traceabilitymicroservice.repository.TraceLogSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TraceLogServiceImpl implements TraceLogService {

    private final TraceLogRepository traceLogRepository;
    private final TraceLogMapper traceLogMapper;

    private static final int PAGE_SIZE = 25;

    @Override
    @Transactional
    public void save(TraceLogRequestDTO dto) {
        TraceLog entity = traceLogMapper.toEntity(dto);
        traceLogRepository.save(entity);
        log.info("TraceLog saved: {} {} {} {}",
                dto.getUsername(), dto.getMethod(),
                dto.getEndpoint(), dto.getStatusCode());
    }

    @Override
    public TraceLogPageResponseDTO search(TraceLogSearchDTO dto) {
        int pageNumber = dto.getPage() > 0 ? dto.getPage() : 0;

        Pageable pageable = PageRequest.of(
                pageNumber,
                PAGE_SIZE,
                Sort.by("timestamp").descending()
        );

        Page<TraceLog> page = traceLogRepository.findAll(
                TraceLogSpecification.search(
                        nullIfBlank(dto.getUsername()),
                        nullIfBlank(dto.getServiceName()),
                        nullIfBlank(dto.getMethod()),
                        nullIfBlank(dto.getEndpoint()),
                        nullIfBlank(dto.getIpAddress()),
                        dto.getStatusCode(),
                        dto.getFrom(),
                        dto.getTo()
                ),
                pageable
        );

        return traceLogMapper.toPageDTO(page);
    }

    private String nullIfBlank(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}