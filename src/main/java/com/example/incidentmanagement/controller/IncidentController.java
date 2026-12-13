package com.example.incidentmanagement.controller;

import com.example.incidentmanagement.domain.IncidentSeverity;
import com.example.incidentmanagement.domain.IncidentStatus;
import com.example.incidentmanagement.dto.CreateIncidentRequest;
import com.example.incidentmanagement.dto.IncidentDto;
import com.example.incidentmanagement.dto.IncidentPageResponse;
import com.example.incidentmanagement.dto.UpdateIncidentStatusRequest;
import com.example.incidentmanagement.service.IncidentService;
import com.example.incidentmanagement.exception.InvalidPaginationException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.net.URI;
import java.util.Set;

@RestController
@RequestMapping("/api/incidents")
@Tag(name = "Incidents", description = "Incident lifecycle management")
public class IncidentController {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "id", "name", "status", "severity", "createdAt", "updatedAt"
    );

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an incident by ID")
    public IncidentDto getIncidentById(@PathVariable Long id) {
        return incidentService.getIncidentById(id);
    }


    @PatchMapping("/{id}/status")
    @Operation(summary = "Change an incident status")
    public IncidentDto changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateIncidentStatusRequest request
    ) {
        return incidentService.changeStatus(id, request);
    }


    @GetMapping()
    @Operation(summary = "List incidents", description = "Supports pagination, sorting, status and severity filters.")
    public IncidentPageResponse getIncidentList(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) IncidentSeverity severity
    ) {
        validatePageable(pageable);
        return incidentService.getIncidentList(pageable, status, severity);
    }

    private void validatePageable(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())) {
                throw new InvalidPaginationException(
                        "Unsupported sort property: " + order.getProperty()
                );
            }
        });
    }

    @PostMapping
    @Operation(summary = "Create an incident")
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
