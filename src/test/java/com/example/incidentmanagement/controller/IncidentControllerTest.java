package com.example.incidentmanagement.controller;

import com.example.incidentmanagement.dto.IncidentDto;
import com.example.incidentmanagement.service.IncidentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
        when(incidentService.getIncidentList()).thenReturn(List.of(incident));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Network outage"))
                .andExpect(jsonPath("$[0].status").value("Open"))
                .andExpect(jsonPath("$[0].description")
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
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Incident not found with id: 99"
                ));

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
}
