package com.example.incidentmanagement.dto;

public record IncidentDto(
        Long id,
        String name,
        String status,
        String description
) {
}
