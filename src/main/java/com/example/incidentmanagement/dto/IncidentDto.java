package com.example.incidentmanagement.dto;

import java.time.OffsetDateTime;

public record IncidentDto(
        Long id,
        String name,
        String status,
        String severity,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
