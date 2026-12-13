package com.example.incidentmanagement.integration;

import com.example.incidentmanagement.domain.Incident;
import com.example.incidentmanagement.domain.IncidentSeverity;
import com.example.incidentmanagement.domain.IncidentStatus;
import com.example.incidentmanagement.repository.IncidentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class IncidentRepositoryIntegrationTest {

    @Autowired
    private IncidentRepository incidentRepository;

    @Test
    void findsIncidentsByStatusAndSeverityWithPaginationAndSorting() {
        incidentRepository.save(new Incident("Critical outage", "Database unavailable", IncidentSeverity.CRITICAL));
        incidentRepository.save(new Incident("High outage", "API unavailable", IncidentSeverity.HIGH));

        Page<Incident> result = incidentRepository.findByStatusAndSeverity(
                IncidentStatus.OPEN,
                IncidentSeverity.CRITICAL,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        assertEquals(1, result.getTotalElements());
        assertEquals("Critical outage", result.getContent().getFirst().getName());
    }
}
