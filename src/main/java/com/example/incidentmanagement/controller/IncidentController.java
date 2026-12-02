package com.example.incidentmanagement.controller;

import com.example.incidentmanagement.dto.IncidentDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    @GetMapping("/hello")
    public String hello() {
        return "Merhaba, Incident Management API!";
    }

    @GetMapping("/sample")
    public IncidentDto sample() {
        return new IncidentDto(1L, "Sample Incident", "Open", "This is a sample incident.");
    }

}
