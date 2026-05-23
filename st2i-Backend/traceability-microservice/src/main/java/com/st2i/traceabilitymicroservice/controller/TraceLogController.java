package com.st2i.traceabilitymicroservice.controller;

import com.st2i.st2isharedrbac.annotation.RequirePermission;
import com.st2i.st2isharedrbac.core.PermissionAction;
import com.st2i.traceabilitymicroservice.dto.TraceLogPageResponseDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogRequestDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogSearchDTO;
import com.st2i.traceabilitymicroservice.service.TraceLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/traces")
@RequiredArgsConstructor
public class TraceLogController {

    private static final String MODULE_NAME = "traçabilité";

    private final TraceLogService traceLogService;


    @PostMapping
    public ResponseEntity<Void> save(@RequestBody TraceLogRequestDTO dto) {
        traceLogService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @PostMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<TraceLogPageResponseDTO> search(
            @RequestBody TraceLogSearchDTO searchDTO
    ) {
        return ResponseEntity.ok(traceLogService.search(searchDTO));
    }
}