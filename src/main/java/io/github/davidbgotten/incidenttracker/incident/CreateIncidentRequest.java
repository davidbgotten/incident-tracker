package io.github.davidbgotten.incidenttracker.incident;

public record CreateIncidentRequest(String title, String description, IncidentType type, Severity severity) {
    
}