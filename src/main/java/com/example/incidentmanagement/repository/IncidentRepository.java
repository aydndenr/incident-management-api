package com.example.incidentmanagement.repository;

import com.example.incidentmanagement.domain.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
}
