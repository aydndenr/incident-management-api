package com.example.incidentmanagement.controller;

import com.example.incidentmanagement.dto.IncidentDto;
import com.example.incidentmanagement.dto.IncidentPageResponse;
import com.example.incidentmanagement.domain.IncidentStatus;
import com.example.incidentmanagement.domain.IncidentSeverity;
import com.example.incidentmanagement.exception.IncidentNotFoundException;
import com.example.incidentmanagement.service.IncidentService;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IncidentController.class)
class IncidentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IncidentService incidentService;

    @Test
    void getIncidents_returnsOkAndIncidentList() throws Exception {
        IncidentDto incident = new IncidentDto(
                1L,
                "Network outage",
                "Open",
                "HIGH",
                "Office network is unavailable.",
                null,
                null
        );
        when(incidentService.getIncidentList(any(), any(), any()))
                .thenReturn(new IncidentPageResponse(List.of(incident), 0, 20, 1, 1, true, true));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Network outage"))
                .andExpect(jsonPath("$.content[0].status").value("Open"))
                .andExpect(jsonPath("$.content[0].description")
                        .value("Office network is unavailable."));
    }

    @Test
    void getIncidentById_whenIncidentExists_returnsOkAndIncident() throws Exception {
        IncidentDto incident = new IncidentDto(
                1L,
                "Network outage",
                "Open",
                "HIGH",
                "Office network is unavailable.",
                null,
                null
        );
        when(incidentService.getIncidentById(1L)).thenReturn(incident);

        mockMvc.perform(get("/api/incidents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Network outage"))
                .andExpect(jsonPath("$.status").value("Open"))
                .andExpect(jsonPath("$.description")
                        .value("Office network is unavailable."));
    }

    @Test
    void getIncidentById_whenIncidentDoesNotExist_returnsNotFound() throws Exception {
        when(incidentService.getIncidentById(99L))
                .thenThrow(new IncidentNotFoundException(99L));

        mockMvc.perform(get("/api/incidents/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createIncident_whenRequestIsValid_returnsCreatedIncident() throws Exception {
        IncidentDto createdIncident = new IncidentDto(
                10L,
                "Payment service outage",
                "OPEN",
                "CRITICAL",
                "Payments are failing.",
                null,
                null
        );
        when(incidentService.createIncident(any())).thenReturn(createdIncident);

        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Payment service outage",
                                  "description": "Payments are failing.",
                                  "severity": "CRITICAL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/incidents/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.severity").value("CRITICAL"));
    }

    @Test
    void getIncidents_passesPaginationAndFiltersToService() throws Exception {
        when(incidentService.getIncidentList(any(), any(), any()))
                .thenReturn(new IncidentPageResponse(List.of(), 1, 5, 0, 0, false, true));

        mockMvc.perform(get("/api/incidents?page=1&size=5&sort=name,asc&status=OPEN&severity=HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5));

        verify(incidentService).getIncidentList(any(),
                org.mockito.ArgumentMatchers.eq(IncidentStatus.OPEN),
                org.mockito.ArgumentMatchers.eq(IncidentSeverity.HIGH));
    }

    @Test
    void createIncident_whenRequestIsInvalid_returnsStandardizedError() throws Exception {
        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"severity\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/incidents"));
    }

    @Test
    void changeStatus_whenTransitionIsValid_returnsUpdatedIncident() throws Exception {
        IncidentDto updated = new IncidentDto(1L, "Network outage", "ACKNOWLEDGED", "HIGH", "Office network is unavailable.", null, null);
        when(incidentService.changeStatus(any(), any())).thenReturn(updated);

        mockMvc.perform(patch("/api/incidents/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACKNOWLEDGED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACKNOWLEDGED"));
    }

    @Test
    void changeStatus_whenRequestIsInvalid_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/api/incidents/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getIncidents_whenSortPropertyIsNotAllowed_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/incidents?sort=secretField,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/incidents"));
    }

    @Test
    void getIncidents_whenFilterValueIsInvalid_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/incidents?status=UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void changeStatus_whenOptimisticLockingFails_returnsConflict() throws Exception {
        when(incidentService.changeStatus(any(), any()))
                .thenThrow(new OptimisticLockException());

        mockMvc.perform(patch("/api/incidents/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACKNOWLEDGED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/incidents/1/status"));
    }
}
