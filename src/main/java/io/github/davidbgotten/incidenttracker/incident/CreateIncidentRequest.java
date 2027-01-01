package io.github.davidbgotten.incidenttracker.incident;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(
		@NotBlank @Size(max = 200) String title,
		@NotBlank @Size(max = 1000) String description,
		@NotNull IncidentType type,
		@NotNull Severity severity) {
}