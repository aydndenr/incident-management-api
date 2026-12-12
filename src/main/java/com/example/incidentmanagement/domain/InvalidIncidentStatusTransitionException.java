package com.example.incidentmanagement.domain;

public class InvalidIncidentStatusTransitionException extends RuntimeException {

    public InvalidIncidentStatusTransitionException(
            IncidentStatus currentStatus,
            IncidentStatus targetStatus
    ) {
        super(
                "Cannot change incident status from "
                        + currentStatus + " to " + targetStatus
        );
    }
}
