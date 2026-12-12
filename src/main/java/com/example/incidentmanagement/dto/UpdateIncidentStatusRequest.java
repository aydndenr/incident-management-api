package com.example.incidentmanagement.dto;

import com.example.incidentmanagement.domain.IncidentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateIncidentStatusRequest(
        @NotNull IncidentStatus status
) {
}