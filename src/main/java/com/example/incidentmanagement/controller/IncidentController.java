package com.example.incidentmanagement.controller;

import com.example.incidentmanagement.domain.IncidentSeverity;
import com.example.incidentmanagement.domain.IncidentStatus;
import com.example.incidentmanagement.dto.CreateIncidentRequest;
import com.example.incidentmanagement.dto.IncidentDto;
import com.example.incidentmanagement.dto.IncidentPageResponse;
import com.example.incidentmanagement.dto.UpdateIncidentStatusRequest;
import com.example.incidentmanagement.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping("/{id}")
    public IncidentDto getIncidentById(@PathVariable Long id) {
        return incidentService.getIncidentById(id);
    }


    @PatchMapping("/{id}/status")
    public IncidentDto changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateIncidentStatusRequest request
    ) {
        return incidentService.changeStatus(id, request);
    }


    @GetMapping()
    public IncidentPageResponse getIncidentList(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) IncidentSeverity severity
    ) {
        return incidentService.getIncidentList(pageable, status, severity);
    }

    @PostMapping
    public ResponseEntity<IncidentDto> createIncident(
            @Valid @RequestBody CreateIncidentRequest request
    ) {
        IncidentDto createdIncident = incidentService.createIncident(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdIncident.id())
                .toUri();

        return ResponseEntity.created(location).body(createdIncident);
    }

}
