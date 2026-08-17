package com.bai2.dto;

public record IncidentExtraction(
        String incidentType,
        String description,
        String location,
        String severity,
        String driverName
) {
}
