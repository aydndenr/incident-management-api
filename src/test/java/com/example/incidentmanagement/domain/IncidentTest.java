package com.example.incidentmanagement.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class IncidentTest {

    @Test
    void shouldCreateIncidentWithOpenStatus() {
        Incident incident = createIncident();

        assertEquals(IncidentStatus.OPEN, incident.getStatus());
        assertEquals(IncidentSeverity.HIGH, incident.getSeverity());
        assertEquals("Service outage", incident.getName());
        assertEquals("Service is unavailable", incident.getDescription());
    }

    @ParameterizedTest
    @CsvSource({
            "OPEN, ACKNOWLEDGED",
            "OPEN, CANCELLED",
            "ACKNOWLEDGED, IN_PROGRESS",
            "ACKNOWLEDGED, CANCELLED",
            "IN_PROGRESS, RESOLVED",
            "IN_PROGRESS, CANCELLED",
            "RESOLVED, IN_PROGRESS",
            "RESOLVED, CLOSED"
    })
    void shouldAllowValidStatusTransition(
            IncidentStatus currentStatus,
            IncidentStatus targetStatus) {

        Incident incident = createIncidentWithStatus(currentStatus);

        incident.changeStatus(targetStatus);

        assertEquals(targetStatus, incident.getStatus());
    }

    @ParameterizedTest
    @CsvSource({
            "OPEN, OPEN",
            "OPEN, IN_PROGRESS",
            "OPEN, RESOLVED",
            "OPEN, CLOSED",
            "ACKNOWLEDGED, OPEN",
            "ACKNOWLEDGED, ACKNOWLEDGED",
            "ACKNOWLEDGED, RESOLVED",
            "ACKNOWLEDGED, CLOSED",
            "IN_PROGRESS, OPEN",
            "IN_PROGRESS, ACKNOWLEDGED",
            "IN_PROGRESS, IN_PROGRESS",
            "IN_PROGRESS, CLOSED",
            "RESOLVED, OPEN",
            "RESOLVED, ACKNOWLEDGED",
            "RESOLVED, RESOLVED",
            "RESOLVED, CANCELLED"
    })
    void shouldRejectInvalidStatusTransition(
            IncidentStatus currentStatus,
            IncidentStatus targetStatus) {

        Incident incident = createIncidentWithStatus(currentStatus);

        assertThrows(
                InvalidIncidentStatusTransitionException.class,
                () -> incident.changeStatus(targetStatus)
        );

        assertEquals(currentStatus, incident.getStatus());
    }

    @ParameterizedTest
    @EnumSource(IncidentStatus.class)
    void shouldRejectTransitionsFromClosedStatus(
            IncidentStatus targetStatus) {

        Incident incident = createIncidentWithStatus(
                IncidentStatus.CLOSED
        );

        assertThrows(
                InvalidIncidentStatusTransitionException.class,
                () -> incident.changeStatus(targetStatus)
        );

        assertEquals(IncidentStatus.CLOSED, incident.getStatus());
    }

    @ParameterizedTest
    @EnumSource(IncidentStatus.class)
    void shouldRejectTransitionsFromCancelledStatus(
            IncidentStatus targetStatus) {

        Incident incident = createIncidentWithStatus(
                IncidentStatus.CANCELLED
        );

        assertThrows(
                InvalidIncidentStatusTransitionException.class,
                () -> incident.changeStatus(targetStatus)
        );

        assertEquals(IncidentStatus.CANCELLED, incident.getStatus());
    }

    @ParameterizedTest
    @EnumSource(IncidentStatus.class)
    void shouldRejectNullStatus(IncidentStatus currentStatus) {
        Incident incident = createIncidentWithStatus(currentStatus);

        assertThrows(
                InvalidIncidentStatusTransitionException.class,
                () -> incident.changeStatus(null)
        );

        assertEquals(currentStatus, incident.getStatus());
    }

    private Incident createIncident() {
        return new Incident(
                "Service outage",
                "Service is unavailable",
                IncidentSeverity.HIGH
        );
    }

    private Incident createIncidentWithStatus(IncidentStatus status) {
        Incident incident = createIncident();

        switch (status) {
            case OPEN -> {
            }
            case ACKNOWLEDGED ->
                    incident.changeStatus(IncidentStatus.ACKNOWLEDGED);

            case IN_PROGRESS -> {
                incident.changeStatus(IncidentStatus.ACKNOWLEDGED);
                incident.changeStatus(IncidentStatus.IN_PROGRESS);
            }
            case RESOLVED -> {
                incident.changeStatus(IncidentStatus.ACKNOWLEDGED);
                incident.changeStatus(IncidentStatus.IN_PROGRESS);
                incident.changeStatus(IncidentStatus.RESOLVED);
            }
            case CLOSED -> {
                incident.changeStatus(IncidentStatus.ACKNOWLEDGED);
                incident.changeStatus(IncidentStatus.IN_PROGRESS);
                incident.changeStatus(IncidentStatus.RESOLVED);
                incident.changeStatus(IncidentStatus.CLOSED);
            }
            case CANCELLED ->
                    incident.changeStatus(IncidentStatus.CANCELLED);
        }

        return incident;
    }
}