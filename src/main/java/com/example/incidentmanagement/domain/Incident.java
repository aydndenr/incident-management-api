package com.example.incidentmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentSeverity severity;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;


    public void changeStatus(IncidentStatus newStatus) {
        if (newStatus == null) {
            throw new InvalidIncidentStatusTransitionException(this.status, newStatus);
        }

        boolean allowed = switch (this.status) {
            case OPEN ->
                    newStatus == IncidentStatus.ACKNOWLEDGED
                            || newStatus == IncidentStatus.CANCELLED;

            case ACKNOWLEDGED ->
                    newStatus == IncidentStatus.IN_PROGRESS
                            || newStatus == IncidentStatus.CANCELLED;

            case IN_PROGRESS ->
                    newStatus == IncidentStatus.RESOLVED
                            || newStatus == IncidentStatus.CANCELLED;

            case RESOLVED ->
                    newStatus == IncidentStatus.IN_PROGRESS
                            || newStatus == IncidentStatus.CLOSED;

            case CLOSED, CANCELLED -> false;
        };

        if (!allowed) {
            throw new InvalidIncidentStatusTransitionException(this.status, newStatus);
        }

        this.status = newStatus;
    }

    protected Incident() {
    }

    public Incident(String name, String description, IncidentSeverity severity) {
        this.name = name;
        this.description = description;
        this.severity = severity;
        this.status = IncidentStatus.OPEN;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public IncidentSeverity getSeverity() {
        return severity;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
