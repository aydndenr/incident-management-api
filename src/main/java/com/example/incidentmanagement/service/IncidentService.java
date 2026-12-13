package com.example.incidentmanagement.service;

import com.example.incidentmanagement.domain.Incident;
import com.example.incidentmanagement.domain.IncidentSeverity;
import com.example.incidentmanagement.domain.IncidentStatus;
import com.example.incidentmanagement.dto.CreateIncidentRequest;
import com.example.incidentmanagement.dto.IncidentDto;
import com.example.incidentmanagement.dto.IncidentPageResponse;
import com.example.incidentmanagement.dto.UpdateIncidentStatusRequest;
import com.example.incidentmanagement.repository.IncidentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Transactional(readOnly = true)
    public IncidentPageResponse getIncidentList(
            Pageable pageable,
            IncidentStatus status,
            IncidentSeverity severity
    ) {
        Page<Incident> incidents;
        if (status != null && severity != null) {
            incidents = incidentRepository.findByStatusAndSeverity(status, severity, pageable);
        } else if (status != null) {
            incidents = incidentRepository.findByStatus(status, pageable);
        } else if (severity != null) {
            incidents = incidentRepository.findBySeverity(severity, pageable);
        } else {
            incidents = incidentRepository.findAll(pageable);
        }
        return new IncidentPageResponse(
                incidents.map(this::toDto).getContent(),
                incidents.getNumber(),
                incidents.getSize(),
                incidents.getTotalElements(),
                incidents.getTotalPages(),
                incidents.isFirst(),
                incidents.isLast()
        );
    }

    @Transactional(readOnly = true)
    public IncidentDto getIncidentById(Long id) {
        return incidentRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Incident not found with id: " + id
                ));
    }

    @Transactional
    public IncidentDto createIncident(CreateIncidentRequest request) {
        Incident incident = new Incident(
                request.name().trim(),
                request.description(),
                request.severity()
        );
        return toDto(incidentRepository.save(incident));
    }

    private IncidentDto toDto(Incident incident) {
        return new IncidentDto(
                incident.getId(),
                incident.getName(),
                incident.getStatus().name(),
                incident.getSeverity().name(),
                incident.getDescription(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }

    @Transactional
    public IncidentDto changeStatus(
            Long id,
            UpdateIncidentStatusRequest request
    ) {

        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Incident not found with id: " + id
                ));
        incident.changeStatus(request.status());
        return toDto(incident);
    }
}
