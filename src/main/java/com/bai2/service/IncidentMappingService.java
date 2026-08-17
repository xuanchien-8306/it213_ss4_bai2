package com.bai2.service;

import com.bai2.dto.IncidentExtraction;
import com.bai2.entity.IncidentReport;
import org.springframework.stereotype.Service;

@Service
public class IncidentMappingService {

    public IncidentReport mapToEntity(IncidentExtraction extraction) {

        validate(extraction);

        return new IncidentReport(
                extraction.incidentType(),
                extraction.description(),
                extraction.location(),
                extraction.severity(),
                extraction.driverName()
        );
    }

    private void validate(IncidentExtraction extraction) {

        if (extraction == null) {
            throw new IllegalArgumentException(
                    "Incident extraction must not be null"
            );
        }

        if (isBlank(extraction.incidentType())) {
            throw new IllegalArgumentException(
                    "Incident type must not be blank"
            );
        }

        if (isBlank(extraction.description())) {
            throw new IllegalArgumentException(
                    "Incident description must not be blank"
            );
        }

        if (isBlank(extraction.severity())) {
            throw new IllegalArgumentException(
                    "Incident severity must not be blank"
            );
        }

        if (!isValidSeverity(extraction.severity())) {
            throw new IllegalArgumentException(
                    "Invalid incident severity"
            );
        }
    }

    private boolean isValidSeverity(String severity) {
        return "LOW".equalsIgnoreCase(severity)
                || "MEDIUM".equalsIgnoreCase(severity)
                || "HIGH".equalsIgnoreCase(severity);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}