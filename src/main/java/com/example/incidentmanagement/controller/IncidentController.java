package com.example.incidentmanagement.controller;

import com.example.incidentmanagement.dto.CreateIncidentRequest;
import com.example.incidentmanagement.dto.IncidentDto;
import com.example.incidentmanagement.dto.UpdateIncidentStatusRequest;
import com.example.incidentmanagement.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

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
    public List<IncidentDto> getIncidentList() {
        return incidentService.getIncidentList();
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
