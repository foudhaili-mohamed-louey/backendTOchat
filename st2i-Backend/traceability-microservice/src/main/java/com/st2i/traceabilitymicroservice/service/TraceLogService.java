package com.st2i.traceabilitymicroservice.service;

import com.st2i.traceabilitymicroservice.dto.TraceLogPageResponseDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogRequestDTO;
import com.st2i.traceabilitymicroservice.dto.TraceLogSearchDTO;

public interface TraceLogService {


    void save(TraceLogRequestDTO dto);


    TraceLogPageResponseDTO search(TraceLogSearchDTO searchDTO);


}