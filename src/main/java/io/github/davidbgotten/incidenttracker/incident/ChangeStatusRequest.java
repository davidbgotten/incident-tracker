package io.github.davidbgotten.incidenttracker.incident;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull IncidentStatus status) {
}