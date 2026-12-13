package com.example.incidentmanagement.dto;

import java.util.List;

public record IncidentPageResponse(
        List<IncidentDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
