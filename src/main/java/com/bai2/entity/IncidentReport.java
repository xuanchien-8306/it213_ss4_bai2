package com.bai2.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "incident_reports")
public class IncidentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String incidentType;

    @Column(nullable = false, length = 2000)
    private String description;

    private String location;

    private String severity;

    private String driverName;

    protected IncidentReport() {
        // Required by JPA
    }

    public IncidentReport(
            String incidentType,
            String description,
            String location,
            String severity,
            String driverName
    ) {
        this.incidentType = incidentType;
        this.description = description;
        this.location = location;
        this.severity = severity;
        this.driverName = driverName;
    }

    public Long getId() {
        return id;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getSeverity() {
        return severity;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setIncidentType(String incidentType) {
        this.incidentType = incidentType;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }
}