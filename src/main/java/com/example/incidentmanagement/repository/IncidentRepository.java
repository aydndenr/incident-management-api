package com.example.incidentmanagement.repository;

import com.example.incidentmanagement.domain.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.incidentmanagement.domain.IncidentSeverity;
import com.example.incidentmanagement.domain.IncidentStatus;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Page<Incident> findByStatus(IncidentStatus status, Pageable pageable);

    Page<Incident> findBySeverity(IncidentSeverity severity, Pageable pageable);

    Page<Incident> findByStatusAndSeverity(
            IncidentStatus status,
            IncidentSeverity severity,
            Pageable pageable
    );
}
