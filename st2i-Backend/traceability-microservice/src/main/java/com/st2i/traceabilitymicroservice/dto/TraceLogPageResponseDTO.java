package com.st2i.traceabilitymicroservice.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TraceLogPageResponseDTO {

    private List<TraceLogResponseDTO> content;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private boolean first;
    private boolean last;
    private int pageSize;
}